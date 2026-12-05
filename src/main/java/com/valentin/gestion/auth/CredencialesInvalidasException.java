package com.valentin.gestion.auth;

public class CredencialesInvalidasException extends RuntimeException {

    // Mensaje genérico a propósito: no se aclara si falló el usuario o la contraseña
    public CredencialesInvalidasException() {
        super("Usuario o contraseña incorrectos");
    }
}