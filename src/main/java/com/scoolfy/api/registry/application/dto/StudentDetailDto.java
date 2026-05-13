package com.scoolfy.api.registry.application.dto;

import java.time.Instant;
import java.util.List;

public record StudentDetailDto(
        Integer studentId,
        String firstName,
        String secondName,
        String firstLastName,
        String secondLastName,
        String idStudent,
        String email,
        String phone,
        String grade,
        String group,
        Boolean active,
        List<String> fingers,
        Instant registryDate
) {
}
