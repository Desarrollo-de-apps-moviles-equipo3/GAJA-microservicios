package com.gaja.reservas.dto;

public record ReporteGrupoResponse(
        String nombre,
        long total,
        long pendientes,
        long aprobadas,
        long rechazadas,
        long canceladas
) {
}
