package com.scoolfy.api.registry.consent.domain;

/**
 * No hay autorizacion vigente para tratar datos biometricos. Se responde 422 CONSENT_REQUIRED.
 */
public class ConsentRequiredException extends RuntimeException {
    public static final String CODE = "CONSENT_REQUIRED";

    public ConsentRequiredException(final String message) {
        super(message);
    }
}
