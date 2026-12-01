package com.gaja.reservas.dto;

/** Conteo de reservas de un usuario o espacio, separado por estado. */
public record ReporteGrupoResponse(
        String nombre,
        long total,
        long pendientes,
        long aprobadas,
        long rechazadas,
        long canceladas
) {
}
