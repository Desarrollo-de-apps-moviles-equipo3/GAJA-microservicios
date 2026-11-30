package com.gaja.usuarios.dto;

import jakarta.validation.constraints.NotNull;

public record PreferenciasRequest(
        @NotNull Boolean notifReservas,
        @NotNull Boolean notifAlertas,
        @NotNull Boolean notifCorreo,
        @NotNull Boolean notifRecordatorios) {
}
