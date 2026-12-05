package com.valentin.gestion.cliente;

public record ClienteResponse(Long id, String nombre, String email) {

    public static ClienteResponse desde(Cliente cliente) {
        return new ClienteResponse(cliente.getId(), cliente.getNombre(), cliente.getEmail());
    }
}