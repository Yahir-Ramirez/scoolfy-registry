package com.scoolfy.api.registry.consent.domain;

/**
 * Quien decide. TITULAR solo aplica cuando el estudiante es mayor de edad.
 */
public enum GuardianRelationship {
    MADRE,
    PADRE,
    ACUDIENTE,
    TITULAR
}
