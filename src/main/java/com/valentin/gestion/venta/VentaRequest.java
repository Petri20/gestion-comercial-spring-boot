package com.valentin.gestion.venta;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record VentaRequest(
        @Schema(description = "Id del cliente que compra", example = "1")
        @NotNull(message = "El cliente es obligatorio")
        Long clienteId,

        @Schema(description = "Productos y cantidades de la venta (al menos uno)")
        @NotEmpty(message = "La venta debe tener al menos un producto")
        @Valid
        List<ItemVentaRequest> items) {
}