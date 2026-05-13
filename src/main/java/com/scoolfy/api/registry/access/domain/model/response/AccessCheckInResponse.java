package com.scoolfy.api.registry.access.domain.model.response;

import com.scoolfy.api.registry.access.domain.model.AccessStatus;

import java.time.Instant;
import java.time.LocalTime;

public record AccessCheckInResponse(
        Integer studentId,
        String fullName,
        String grade,
        String group,
        Instant entryTime,
        LocalTime expectedTime,
        AccessStatus status
) {
}
