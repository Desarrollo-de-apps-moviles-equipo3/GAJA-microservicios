package com.gaja.reservas.dto;

public record ReglasReservaResponse(
        int maxDiasAdelante,
        int horasLimiteCancelacion,
        int horaApertura,
        int horaCierre
) {
}
