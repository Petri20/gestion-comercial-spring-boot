package com.valentin.gestion.venta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VentaResponse(
        Long id,
        LocalDateTime fecha,
        Long clienteId,
        String cliente,
        List<ItemVentaResponse> items,
        BigDecimal total) {

    public static VentaResponse desde(Venta venta) {
        List<ItemVentaResponse> items = venta.getDetalles().stream()
                .map(ItemVentaResponse::desde)
                .toList();

        return new VentaResponse(
                venta.getId(),
                venta.getFecha(),
                venta.getCliente().getId(),
                venta.getCliente().getNombre(),
                items,
                venta.getTotal());
    }
}