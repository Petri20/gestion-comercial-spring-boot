package com.valentin.gestion.cliente;

public class EmailYaRegistradoException extends RuntimeException {

    public EmailYaRegistradoException(String email) {
        super("Ya existe un cliente con el email " + email);
    }
}