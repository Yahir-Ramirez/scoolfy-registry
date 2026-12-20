package com.scoolfy.api.registry.application.service;

import com.scoolfy.api.registry.consent.application.BiometricConsentRequest;
import com.scoolfy.api.registry.consent.application.BiometricConsentService;
import com.scoolfy.api.registry.consent.domain.ConsentDecision;
import com.scoolfy.api.registry.consent.domain.ConsentRequiredException;
import com.scoolfy.api.registry.domain.error.DomainException;
import org.springframework.transaction.annotation.Transactional;

import com.scoolfy.api.registry.application.command.RegisterStudentCommand;
import com.scoolfy.api.registry.application.dto.RegistrySummaryDto;
import com.scoolfy.api.registry.application.dto.RegisteredStudentDto;
import com.scoolfy.api.registry.application.port.in.GetRegistrySummaryIncoming;
import com.scoolfy.api.registry.application.port.in.RegisterStudentIncoming;
import com.scoolfy.api.registry.domain.port.out.GetRegistrySummaryPort;
import com.scoolfy.api.registry.domain.port.out.RegisterStudentPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegistryService implements RegisterStudentIncoming, GetRegistrySummaryIncoming {

    private final RegisterStudentPort registerStudentPort;
    private final GetRegistrySummaryPort getRegistrySummaryPort;
    private final BiometricConsentService consentService;

    private static final int REQUIRED_FINGERPRINTS = 3;

    /**
     * {@inheritDoc}
    **/
    @Override
    @Transactional
    public RegisteredStudentDto registerStudent(RegisterStudentCommand request) {
        BiometricConsentRequest consent = request.consent();
        int fingerprints = request.fingerprints() == null ? 0 : request.fingerprints().size();
        if (consent == null) {
            throw new ConsentRequiredException(
                    "Debe registrar la decision del representante legal sobre el tratamiento de la huella");
        }
        if (consent.decision() == ConsentDecision.DENIED && fingerprints > 0) {
            throw new ConsentRequiredException("No se pueden guardar huellas sin autorizacion");
        }
        if (consent.decision() == ConsentDecision.GRANTED && fingerprints != REQUIRED_FINGERPRINTS) {
            throw new DomainException("Debe enviar exactamente " + REQUIRED_FINGERPRINTS + " huellas");
        }

        RegisteredStudentDto registered = registerStudentPort.registerStudent(request);
        consentService.record(registered.studentId(), consent, request.recordedBy());
        return registered;
    }

    @Override
    public RegistrySummaryDto getSummary() {
        return getRegistrySummaryPort.getSummary();
    }
}
