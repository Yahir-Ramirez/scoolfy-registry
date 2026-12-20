package com.scoolfy.api.registry.access.application.dto;

/**
 * Resultado de la busqueda de porteria. El documento va enmascarado (solo los ultimos 4 digitos).
 */
public record StudentLookupDto(
        Integer studentId,
        String fullName,
        String grade,
        String group,
        String documentLast4,
        boolean hasBiometric
) {
}
