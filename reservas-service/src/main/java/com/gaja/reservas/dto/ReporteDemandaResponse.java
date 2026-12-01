package com.gaja.reservas.dto;

/** Ocupación por hora. Solo considera solicitudes pendientes y reservas aprobadas. */
public record ReporteDemandaResponse(String hora, long reservas) {
}
