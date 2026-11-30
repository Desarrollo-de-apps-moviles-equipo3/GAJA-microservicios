package com.gaja.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AprobarRequest(@NotBlank @Size(max = 30) String rol) {
}
