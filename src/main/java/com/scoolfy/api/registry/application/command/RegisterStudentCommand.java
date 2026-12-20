package com.scoolfy.api.registry.application.command;

import com.scoolfy.api.registry.consent.application.BiometricConsentRequest;

import com.scoolfy.api.registry.domain.model.request.FingerprintCapture;

import java.util.List;

public record RegisterStudentCommand(
        String firstName,
        String secondName,
        String firstLastName,
        String secondLastName,
        String idStudent,
        String email,
        String phone,
        String grade,
        String group,
        List<FingerprintCapture> fingerprints,
        BiometricConsentRequest consent,
        String recordedBy
) {
}
