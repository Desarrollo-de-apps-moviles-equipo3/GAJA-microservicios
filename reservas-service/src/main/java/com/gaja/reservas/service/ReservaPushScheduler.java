package com.gaja.reservas.service;

import com.gaja.reservas.model.Alerta;
import com.gaja.reservas.model.DispositivoPush;
import com.gaja.reservas.repo.AlertaRepository;
import com.gaja.reservas.repo.DispositivoPushRepository;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MessagingErrorCode;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

@Component
public class ReservaPushScheduler {
    private static final Logger log = LoggerFactory.getLogger(ReservaPushScheduler.class);

    private final AlertaRepository alertas;
    private final DispositivoPushRepository dispositivos;
    private final DispositivoPushService registro;
    private final FirebaseApp firebase;

    public ReservaPushScheduler(AlertaRepository alertas, DispositivoPushRepository dispositivos,
                                DispositivoPushService registro,
                                @Value("${FIREBASE_SERVICE_ACCOUNT_JSON:}") String cuentaJson) {
        this.alertas = alertas;
        this.dispositivos = dispositivos;
        this.registro = registro;
        this.firebase = inicializar(cuentaJson);
    }

    private FirebaseApp inicializar(String cuentaJson) {
        if (cuentaJson.isBlank()) return null;
        try {
            var credenciales = GoogleCredentials.fromStream(
                    new ByteArrayInputStream(cuentaJson.getBytes(StandardCharsets.UTF_8)));
            return FirebaseApp.initializeApp(FirebaseOptions.builder()
                    .setCredentials(credenciales).setConnectTimeout(5_000).setReadTimeout(10_000)
                    .build(), "gaja-reservas");
        } catch (Exception e) {
            log.error("No se pudo iniciar Firebase. Revisa FIREBASE_SERVICE_ACCOUNT_JSON.");
            return null;
        }
    }

    @Scheduled(initialDelay = 10_000, fixedDelay = 30_000)
    public void despachar() {
        if (firebase == null) return;

        Instant ahora = Instant.now();
        var pendientes = alertas.findByPushProximoIntentoLessThanEqualOrderByPushProximoIntentoAscIdAsc(
                ahora, PageRequest.of(0, 25));
        for (Alerta alerta : pendientes) {
            Instant ahoraEnvio = Instant.now();
            Instant reservadoHasta = ahoraEnvio.plus(Duration.ofMinutes(10));
            if (alertas.programarSiguienteIntento(alerta.getId(), alerta.getPushProximoIntento(), reservadoHasta) == 1) {
                try {
                    procesar(alerta, ahoraEnvio, reservadoHasta);
                } catch (RuntimeException e) {
                    log.warn("No se pudo procesar el aviso push {}; se retomará al vencer el intento", alerta.getId());
                }
            }
        }
    }

    private void procesar(Alerta alerta, Instant ahora, Instant reservadoHasta) {
        Instant hasta = alerta.getPushHasta();
        boolean reintentar = false;
        if (hasta.isAfter(ahora)) {
            String email = DispositivoPushService.normalizar(alerta.getUsuarioEmail());
            for (DispositivoPush dispositivo : dispositivos.findByUsuarioEmailAndActualizadoEnAfter(
                    email, ahora.minus(DispositivoPushService.VIGENCIA))) {
                reintentar |= !enviar(alerta, dispositivo, hasta);
            }
        }
        alertas.programarSiguienteIntento(alerta.getId(), reservadoHasta,
                reintentar ? ahora.plusSeconds(60) : null);
    }

    private boolean enviar(Alerta alerta, DispositivoPush dispositivo, Instant hasta) {
        long millis = Duration.between(Instant.now(), hasta).toMillis();
        if (millis <= 0) return true;
        try {
            FirebaseMessaging.getInstance(firebase).send(Message.builder()
                    .setToken(dispositivo.getToken())
                    .putData("alertaId", alerta.getId().toString())
                    .putData("tipo", alerta.getPushTipo().name())
                    .putData("vinculo", dispositivo.getVinculo().toString())
                    .putData("vigenteHasta", Long.toString(hasta.toEpochMilli()))
                    .setAndroidConfig(AndroidConfig.builder().setPriority(AndroidConfig.Priority.HIGH)
                            .setTtl(millis).build())
                    .build());
            return true;
        } catch (FirebaseMessagingException e) {
            if (e.getMessagingErrorCode() == MessagingErrorCode.UNREGISTERED
                    || e.getMessagingErrorCode() == MessagingErrorCode.SENDER_ID_MISMATCH) {
                registro.descartarToken(dispositivo);
                return true;
            }
            log.warn("Se reintentará el aviso push de la alerta {} ({})",
                    alerta.getId(), e.getMessagingErrorCode());
            return false;
        }
    }

    @PreDestroy
    void cerrar() {
        if (firebase != null) firebase.delete();
    }
}
