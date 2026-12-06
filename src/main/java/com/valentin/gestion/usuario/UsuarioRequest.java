package com.valentin.gestion.usuario;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @Schema(description = "Nombre de usuario (3 a 30 caracteres: letras, números, punto, guion o guion bajo)",
                example = "vendedor1")
        @NotBlank(message = "El usuario es obligatorio")
        @Pattern(regexp = "^[A-Za-z0-9_.-]{3,30}$",
                message = "El usuario debe tener entre 3 y 30 caracteres: letras, números, punto, guion o guion bajo")
        String username,

        @Schema(description = "Contraseña (mínimo 8 caracteres)", example = "vendedor123")
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
        String password,

        @Schema(description = "Rol del usuario", example = "VENDEDOR")
        @NotNull(message = "El rol es obligatorio")
        Rol rol) {
}