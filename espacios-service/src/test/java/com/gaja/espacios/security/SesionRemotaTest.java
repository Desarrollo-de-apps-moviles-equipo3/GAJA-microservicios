package com.gaja.espacios.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Prueba SesionRemota contra un servidor falso que hace de usuarios-service. */
class SesionRemotaTest {

    private HttpServer servidor;
    private final AtomicInteger llamadas = new AtomicInteger();
    private volatile int respuesta = 204;
    private volatile String cabeceraRecibida;

    @BeforeEach
    void levantarServidor() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        servidor.createContext("/api/sesion/vigente", intercambio -> {
            llamadas.incrementAndGet();
            cabeceraRecibida = intercambio.getRequestHeaders().getFirst("Authorization");
            intercambio.sendResponseHeaders(respuesta, -1);
            intercambio.close();
        });
        servidor.start();
    }

    @AfterEach
    void detenerServidor() {
        servidor.stop(0);
    }

    private String url() {
        return "http://localhost:" + servidor.getAddress().getPort();
    }

    @Test
    void sesionVigenteSeAcepta_yViajaElToken() {
        SesionRemota sesion = new SesionRemota(true, true, 30, url());

        assertThat(sesion.estaVigente("s1", "abc")).isTrue();
        assertThat(cabeceraRecibida).isEqualTo("Bearer abc");
    }

    @Test
    void sesionCerradaSeRechaza() {
        respuesta = 401;
        SesionRemota sesion = new SesionRemota(true, true, 30, url());

        assertThat(sesion.estaVigente("s1", "abc")).isFalse();
    }

    @Test
    void laRespuestaSeGuardaEnMemoria() {
        SesionRemota sesion = new SesionRemota(true, true, 30, url());

        sesion.estaVigente("s1", "abc");
        sesion.estaVigente("s1", "abc");
        sesion.estaVigente("s1", "abc");

        assertThat(llamadas.get()).isEqualTo(1);
    }

    @Test
    void sinMemoriaSeConsultaCadaVez() {
        SesionRemota sesion = new SesionRemota(true, true, 0, url());

        sesion.estaVigente("s1", "abc");
        sesion.estaVigente("s1", "abc");

        assertThat(llamadas.get()).isEqualTo(2);
    }

    @Test
    void siUsuariosFallaYSePermite_laPeticionPasa() {
        respuesta = 500;
        SesionRemota sesion = new SesionRemota(true, true, 30, url());

        assertThat(sesion.estaVigente("s1", "abc")).isTrue();
    }

    @Test
    void siUsuariosFallaYNoSePermite_laPeticionSeBloquea() {
        respuesta = 500;
        SesionRemota sesion = new SesionRemota(true, false, 30, url());

        assertThat(sesion.estaVigente("s1", "abc")).isFalse();
    }

    @Test
    void siUsuariosEstaCaido_sigueLaPoliticaConfigurada() {
        String direccion = url();
        servidor.stop(0);

        assertThat(new SesionRemota(true, true, 30, direccion).estaVigente("s1", "abc")).isTrue();
        assertThat(new SesionRemota(true, false, 30, direccion).estaVigente("s2", "abc")).isFalse();
    }

    @Test
    void desactivadaNoConsultaNada() {
        SesionRemota sesion = new SesionRemota(false, false, 30, url());

        assertThat(sesion.estaVigente("s1", "abc")).isTrue();
        assertThat(llamadas.get()).isZero();
    }
}
