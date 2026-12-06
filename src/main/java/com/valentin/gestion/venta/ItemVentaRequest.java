package com.valentin.gestion.venta;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemVentaRequest(
        @Schema(description = "Id del producto a vender", example = "1")
        @NotNull(message = "El producto es obligatorio")
        Long productoId,

        @Schema(description = "Cantidad de unidades (mayor a 0)", example = "2")
        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a 0")
        Integer cantidad) {
}