package com.scoolfy.api.registry.auth.application;

/**
 * Credenciales invalidas, usuario inactivo o sin rol de acceso.
 * El mensaje es siempre el mismo para no revelar si el usuario existe.
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Usuario o contrasena incorrectos");
    }
}
