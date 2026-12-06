package com.valentin.gestion.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(description = "Nombre de usuario", example = "admin")
        @NotBlank(message = "El usuario es obligatorio")
        String username,

        @Schema(description = "Contraseña", example = "admin1234")
        @NotBlank(message = "La contraseña es obligatoria")
        String password) {
}