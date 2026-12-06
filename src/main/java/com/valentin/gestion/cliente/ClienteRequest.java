package com.valentin.gestion.cliente;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ClienteRequest(
        @Schema(description = "Nombre del cliente", example = "Estudio Ríos")
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @Schema(description = "Email único del cliente", example = "contacto@rios.com")
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido")
        String email) {
}