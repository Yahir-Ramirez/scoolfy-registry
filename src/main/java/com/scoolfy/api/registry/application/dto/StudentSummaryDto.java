package com.scoolfy.api.registry.application.dto;

public record StudentSummaryDto(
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
        Boolean active
) {
}
