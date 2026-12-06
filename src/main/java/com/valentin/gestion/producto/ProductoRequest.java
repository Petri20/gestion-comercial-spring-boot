package com.valentin.gestion.producto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProductoRequest(
        @Schema(description = "Nombre del producto", example = "Resma A4")
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @Schema(description = "Precio unitario (mayor a 0)", example = "4500")
        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
        BigDecimal precio,

        @Schema(description = "Unidades disponibles (0 o más)", example = "100")
        @NotNull(message = "El stock es obligatorio")
        @PositiveOrZero(message = "El stock no puede ser negativo")
        Integer stock) {
}