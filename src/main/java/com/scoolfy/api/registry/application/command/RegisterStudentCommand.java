package com.scoolfy.api.registry.application.command;

public record RegisterStudentCommand(
        String firstName,
        String secondName,
        String firstLastName,
        String secondLastName,
        String idStudent,
        String email,
        String phone,
        String grade,
        String group
) {
}
