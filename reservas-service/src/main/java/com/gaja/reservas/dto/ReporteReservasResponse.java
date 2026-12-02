package com.gaja.reservas.dto;

import java.time.LocalDate;
import java.util.List;

public record ReporteReservasResponse(
        String periodo,
        String agrupacion,
        LocalDate desde,
        LocalDate hasta,
        long totalReservas,
        long pendientes,
        long aprobadas,
        long rechazadas,
        long canceladas,
        List<ReporteGrupoResponse> agrupaciones,
        List<ReporteDemandaResponse> horariosMayorDemanda
) {
}
