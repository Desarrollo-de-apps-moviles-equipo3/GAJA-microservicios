package com.gaja.reservas.dto;

import java.time.LocalDate;

/** Datos mínimos que necesita el calendario; no expone correo ni motivo de la reserva. */
public record AgendaReservaResponse(String espacio, LocalDate fecha, String horario) {
}
