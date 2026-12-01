package com.gaja.reservas.dto;

import jakarta.validation.constraints.Size;

public record ActualizarAfectacionBloqueoRequest(
        boolean afectada,
        @Size(max = 200, message = "El motivo no puede superar 200 caracteres")
        String motivoBloqueo
) {
}
