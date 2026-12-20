package com.scoolfy.api.registry.access.domain.model.response;

import com.scoolfy.api.registry.access.domain.model.AccessStatus;
import com.scoolfy.api.registry.access.domain.model.CheckInResult;
import com.scoolfy.api.registry.access.domain.model.EntryMethod;

import java.time.Instant;
import java.time.LocalTime;

/**
 * Respuesta de un ingreso. Si {@code result} es {@code ALREADY_REGISTERED}, la hora, el estado
 * y el metodo corresponden al primer ingreso del dia.
 */
public record AccessCheckInResponse(
        CheckInResult result,
        Integer studentId,
        String fullName,
        String grade,
        String group,
        Instant entryTime,
        LocalTime expectedTime,
        AccessStatus status,
        EntryMethod method
) {
}
