package com.valentin.gestion.venta;

import java.math.BigDecimal;

public record ItemVentaResponse(
        Long productoId,
        String producto,
        int cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal) {

    public static ItemVentaResponse desde(DetalleVenta detalle) {
        return new ItemVentaResponse(
                detalle.getProducto().getId(),
                detalle.getProducto().getNombre(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getSubtotal());
    }
}