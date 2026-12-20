package com.scoolfy.api.registry.access.domain.model;

/**
 * Resultado de un intento de ingreso. Solo se permite un ingreso por estudiante y dia.
 */
public enum CheckInResult {
    REGISTERED,
    ALREADY_REGISTERED
}
