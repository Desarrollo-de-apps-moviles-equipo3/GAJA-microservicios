package com.gaja.reservas.service;

import com.gaja.reservas.model.Reserva;
import com.gaja.reservas.model.TipoPushReserva;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

/** Reúne las alertas de la app y los correos asociados a una reserva. */
@Service
public class ReservaNotificacionService {

    private final AlertaService alertaService;
    private final CorreoReservasService correoService;

    @Value("${gaja.alertas.admin-emails:admin@gaja.cl}")
    private String adminEmails;

    public ReservaNotificacionService(
            AlertaService alertaService,
            CorreoReservasService correoService
    ) {
        this.alertaService = alertaService;
        this.correoService = correoService;
    }

    public void nuevaSolicitudParaAdministracion(Reserva reserva) {
        String asunto = "Nueva solicitud de reserva";
        String mensaje = "Nueva solicitud de " + reserva.getUsuarioEmail() + " para "
                + reserva.getEspacio() + " el " + reserva.getFecha() + " de "
                + reserva.getHorario() + ". Motivo: " + reserva.getMotivo();

        correoService.enviar(
                reserva.getUsuarioEmail(),
                "Recibimos tu solicitud de reserva",
                "Recibimos tu solicitud para " + reserva.getEspacio() + " el "
                        + reserva.getFecha() + " de " + reserva.getHorario()
                        + ". Te avisaremos cuando administración la revise."
        );

        for (String email : correosAdministracion()) {
            if (email.equalsIgnoreCase(reserva.getUsuarioEmail())) continue;
            alertaService.crearAlerta(email, reserva.getId(), mensaje);
            correoService.enviar(email, asunto, mensaje);
        }
    }

    public void cambioEstadoParaUsuario(Reserva reserva, String mensaje) {
        String asunto = switch (reserva.getEstado()) {
            case APROBADA -> "Tu reserva fue aprobada";
            case RECHAZADA -> "Tu solicitud de reserva fue rechazada";
            default -> "Actualización de tu solicitud de reserva";
        };
        correoService.enviar(reserva.getUsuarioEmail(), asunto, mensaje);
    }

    public void recordatorioParaUsuario(Reserva reserva, Instant inicio) {
        String mensaje = "Te recordamos que tienes una reserva para " + reserva.getEspacio()
                + " el " + reserva.getFecha() + " de " + reserva.getHorario() + ".";

        if (!reserva.isRecordatorioAlertaEnviado()) {
            alertaService.crearAlertaPush(reserva.getUsuarioEmail(), reserva.getId(), mensaje,
                    TipoPushReserva.RECORDATORIO, inicio);
            reserva.setRecordatorioAlertaEnviado(true);
        }
        if (!reserva.isRecordatorioCorreoEnviado()
                && correoService.enviar(reserva.getUsuarioEmail(), "Recordatorio de reserva", mensaje)) {
            reserva.setRecordatorioCorreoEnviado(true);
        }
    }

    private List<String> correosAdministracion() {
        if (adminEmails == null || adminEmails.isBlank()) return List.of();
        return Arrays.stream(adminEmails.split("[,;\\s]+"))
                .map(String::trim)
                .filter(email -> !email.isBlank())
                .distinct()
                .toList();
    }
}
