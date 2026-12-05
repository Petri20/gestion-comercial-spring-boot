package com.valentin.gestion.venta;

public class VentaNoEncontradaException extends RuntimeException {

    public VentaNoEncontradaException(Long id) {
        super("No existe una venta con id " + id);
    }
}