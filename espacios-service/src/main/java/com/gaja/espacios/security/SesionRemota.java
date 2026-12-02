package com.gaja.espacios.security;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Pregunta al servicio de usuarios si una sesión sigue vigente (si nadie cerró esa sesión).
 *
 * Los tokens se validan por firma en cada servicio, pero el cierre de sesión solo queda anotado en
 * usuarios. Por eso, después de validar la firma, este componente consulta GET /api/sesion/vigente
 * en usuarios con el mismo token:
 * - 2xx  -> la sesión sigue vigente;
 * - 401  -> la sesión fue cerrada o el token no sirve.
 *
 * Para no hacer una llamada HTTP por cada petición, la respuesta se guarda unos segundos en memoria.
 * Si usuarios no responde (caído o dormido en Render), se aplica gaja.sesion.permitir-si-falla:
 * true deja pasar (el token ya tiene firma válida) y false bloquea.
 */
@Component
public class SesionRemota {

    private static final Logger log = LoggerFactory.getLogger(SesionRemota.class);
    private static final int MAX_ENTRADAS = 2000;
    private static final long CACHE_REVOCADA_MS = Duration.ofMinutes(10).toMillis();

    private record Entrada(boolean vigente, long hasta) { }

    private final boolean activa;
    private final boolean permitirSiFalla;
    private final long cacheVigenteMs;
    private final URI destino;
    private final HttpClient http;
    private final Map<String, Entrada> cache = new ConcurrentHashMap<>();

    public SesionRemota(
            @Value("${gaja.sesion.verificacion-remota:true}") boolean activa,
            @Value("${gaja.sesion.permitir-si-falla:true}") boolean permitirSiFalla,
            @Value("${gaja.sesion.cache-segundos:30}") long cacheSegundos,
            @Value("${usuarios.service.url:https://gaja-usuarios.onrender.com}") String urlUsuarios) {
        this.activa = activa;
        this.permitirSiFalla = permitirSiFalla;
        this.cacheVigenteMs = Duration.ofSeconds(Math.max(cacheSegundos, 0)).toMillis();
        String base = urlUsuarios.endsWith("/") ? urlUsuarios.substring(0, urlUsuarios.length() - 1) : urlUsuarios;
        this.destino = URI.create(base + "/api/sesion/vigente");
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    }

    /** true si la sesión sigue vigente (o no se puede saber y se decidió dejar pasar). */
    public boolean estaVigente(String idSesion, String token) {
        if (!activa || idSesion == null) {
            return true;
        }
        long ahora = System.currentTimeMillis();
        Entrada guardada = cache.get(idSesion);
        if (guardada != null && guardada.hasta() > ahora) {
            return guardada.vigente();
        }

        Boolean respuesta = consultar(token);
        if (respuesta == null) {
            return permitirSiFalla;
        }
        if (cache.size() >= MAX_ENTRADAS) {
            cache.values().removeIf(e -> e.hasta() <= ahora);
            if (cache.size() >= MAX_ENTRADAS) {
                cache.clear();
            }
        }
        long duracion = respuesta ? cacheVigenteMs : CACHE_REVOCADA_MS;
        cache.put(idSesion, new Entrada(respuesta, ahora + duracion));
        return respuesta;
    }

    /** true = vigente, false = cerrada, null = no se pudo saber. */
    private Boolean consultar(String token) {
        try {
            HttpRequest peticion = HttpRequest.newBuilder(destino)
                    .timeout(Duration.ofSeconds(3))
                    .header("Authorization", "Bearer " + token)
                    .GET()
                    .build();
            int estado = http.send(peticion, HttpResponse.BodyHandlers.discarding()).statusCode();
            if (estado >= 200 && estado < 300) {
                return true;
            }
            if (estado == 401) {
                return false;
            }
            log.warn("No se pudo comprobar la sesión en usuarios: respondió {}", estado);
            return null;
        } catch (IOException e) {
            log.warn("No se pudo comprobar la sesión en usuarios: {}", e.getMessage());
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }
}
