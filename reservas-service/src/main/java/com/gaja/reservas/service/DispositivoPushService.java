package com.gaja.reservas.service;

import com.gaja.reservas.model.DispositivoPush;
import com.gaja.reservas.repo.DispositivoPushRepository;
import com.gaja.reservas.security.ProhibidoException;
import jakarta.persistence.EntityManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class DispositivoPushService {
    static final Duration VIGENCIA = Duration.ofDays(30);

    private final DispositivoPushRepository dispositivos;

    private final EntityManager entityManager;

    public DispositivoPushService(DispositivoPushRepository dispositivos, EntityManager entityManager) {
        this.dispositivos = dispositivos;
        this.entityManager = entityManager;
    }

    @Transactional
    public void registrar(String email, UUID vinculo, String token) {
        String propietario = normalizar(email);
        Instant ahora = Instant.now();
        dispositivos.findByVinculo(vinculo).ifPresentOrElse(actual -> {
            if (!actual.getUsuarioEmail().equals(propietario)) {
                throw new ProhibidoException("El dispositivo está vinculado con otra cuenta");
            }
            actual.renovar(token, ahora);
        }, () -> entityManager.persist(new DispositivoPush(vinculo, propietario, token, ahora)));
    }

    @Transactional
    public void desvincular(String email, UUID vinculo) {
        dispositivos.deleteByVinculoAndUsuarioEmail(vinculo, normalizar(email));
    }

    @Transactional
    public void descartarToken(DispositivoPush dispositivo) {
        dispositivos.deleteByVinculoAndToken(dispositivo.getVinculo(), dispositivo.getToken());
    }

    @Scheduled(fixedDelay = 86_400_000, initialDelay = 3_600_000)
    @Transactional
    public void limpiarInactivos() {
        dispositivos.deleteByActualizadoEnBefore(Instant.now().minus(VIGENCIA));
    }

    static String normalizar(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
