package com.scoolfy.api.registry.application.dto;

import com.scoolfy.api.registry.consent.application.ConsentSummaryDto;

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
        Instant registryDate,
        ConsentSummaryDto consent
) {
    public StudentDetailDto withConsent(final ConsentSummaryDto value) {
        return new StudentDetailDto(studentId, firstName, secondName, firstLastName, secondLastName, idStudent,
                email, phone, grade, group, active, fingers, registryDate, value);
    }
}
