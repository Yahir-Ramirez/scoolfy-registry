package com.scoolfy.api.registry.consent.domain;

/**
 * Estado vigente de la autorizacion biometrica de un estudiante.
 */
public enum ConsentStatus {
    GRANTED,
    DENIED,
    REVOKED,
    NONE
}
