package com.gaja.reservas.service;

import com.gaja.reservas.model.EstadoReserva;
import com.gaja.reservas.model.Reserva;
import com.gaja.reservas.repo.ReservaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

/** Busca periódicamente reservas próximas y envía una alerta/correo una sola vez. */
@Component
public class RecordatorioReservaScheduler {

    private static final Logger log = LoggerFactory.getLogger(RecordatorioReservaScheduler.class);
    private static final ZoneId ZONA_GAJA = ZoneId.of("America/Santiago");
    private static final List<EstadoReserva> ESTADOS_ACTIVOS =
            List.of(EstadoReserva.PENDIENTE, EstadoReserva.APROBADA);

    private final ReservaRepository reservaRepository;
    private final ReservaNotificacionService notificacionService;

    public RecordatorioReservaScheduler(
            ReservaRepository reservaRepository,
            ReservaNotificacionService notificacionService
    ) {
        this.reservaRepository = reservaRepository;
        this.notificacionService = notificacionService;
    }

    @Scheduled(
            initialDelayString = "${gaja.recordatorios.espera-inicial-ms:60000}",
            fixedDelayString = "${gaja.recordatorios.intervalo-ms:900000}"
    )
    public void enviarRecordatoriosProximos() {
        LocalDateTime ahora = LocalDateTime.now(ZONA_GAJA);
        LocalDateTime limite = ahora.plusHours(24);
        List<Reserva> reservas = reservaRepository.findByFechaBetweenAndEstadoIn(
                ahora.toLocalDate(), limite.toLocalDate(), ESTADOS_ACTIVOS);

        for (Reserva reserva : reservas) {
            LocalDateTime inicio = inicioReserva(reserva);
            if (inicio == null || !inicio.isAfter(ahora) || inicio.isAfter(limite)) continue;
            if (reserva.isRecordatorioAlertaEnviado() && reserva.isRecordatorioCorreoEnviado()) continue;

            try {
                notificacionService.recordatorioParaUsuario(reserva, inicio.atZone(ZONA_GAJA).toInstant());
                reservaRepository.save(reserva);
            } catch (RuntimeException exception) {
                log.error("No se pudo procesar el recordatorio de la reserva {}", reserva.getId(), exception);
            }
        }
    }

    private LocalDateTime inicioReserva(Reserva reserva) {
        try {
            String inicio = reserva.getHorario().split("-")[0].trim();
            return LocalDateTime.of(reserva.getFecha(), LocalTime.parse(inicio));
        } catch (RuntimeException exception) {
            log.warn("Se omitió el recordatorio porque la reserva {} tiene una hora inválida", reserva.getId());
            return null;
        }
    }
}
