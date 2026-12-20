package com.scoolfy.api.registry.access.domain.model;

/**
 * Motivo obligatorio de un registro manual en porteria.
 */
public enum ManualEntryReason {
    SIN_AUTORIZACION_BIOMETRICA,
    HUELLA_NO_RECONOCIDA,
    LECTOR_FUERA_DE_SERVICIO,
    OTRO
}
