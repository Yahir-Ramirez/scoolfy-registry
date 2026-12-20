package com.scoolfy.api.registry.consent.application;

import com.scoolfy.api.registry.consent.domain.ConsentDecision;
import com.scoolfy.api.registry.consent.domain.ConsentRequiredException;
import com.scoolfy.api.registry.consent.domain.ConsentStatus;
import com.scoolfy.api.registry.consent.persistence.BiometricConsent;
import com.scoolfy.api.registry.consent.persistence.BiometricConsentRepository;
import com.scoolfy.api.registry.domain.error.ResourceNotFoundException;
import com.scoolfy.api.registry.persistence.entity.Student;
import com.scoolfy.api.registry.persistence.repository.FingerprintRepository;
import com.scoolfy.api.registry.persistence.repository.StudentRepository;
import com.scoolfy.api.registry.persistence.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/**
 * Autorizacion biometrica: registro de decisiones, verificacion antes de tratar huellas y revocacion.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BiometricConsentService {

    private final BiometricConsentRepository consentRepository;
    private final StudentRepository studentRepository;
    private final FingerprintRepository fingerprintRepository;
    private final UserRepository userRepository;

    /**
     * Guarda una nueva decision para el estudiante. Si no autoriza, borra las huellas que tuviera.
     */
    @Transactional
    public ConsentSummaryDto record(final Integer studentId, final BiometricConsentRequest request,
                                    final String recordedByUsername) {
        Student student = findStudent(studentId);
        record(student, request, recordedByUsername);
        if (request.decision() == ConsentDecision.DENIED) {
            fingerprintRepository.deleteByIdUser(student.getIdUser());
        }
        return summary(studentId);
    }

    @Transactional
    public BiometricConsent record(final Student student, final BiometricConsentRequest request,
                                   final String recordedByUsername) {
        BiometricConsent consent = new BiometricConsent();
        consent.setStudent(student);
        consent.setDecision(request.decision());
        consent.setGuardianName(request.guardianName().trim());
        consent.setGuardianIdType(request.guardianIdType());
        consent.setGuardianIdNumber(request.guardianIdNumber().trim());
        consent.setGuardianRelationship(request.guardianRelationship());
        consent.setPolicyVersion(request.policyVersion().trim());
        consent.setChannel(request.channel());
        consent.setEvidenceRef(request.evidenceRef() == null || request.evidenceRef().isBlank()
                ? null : request.evidenceRef().trim());
        consent.setDecidedAt(Instant.now());
        consent.setRecordedBy(findUser(recordedByUsername));
        return consentRepository.save(consent);
    }

    /**
     * Lanza {@link ConsentRequiredException} si el estudiante no tiene autorizacion vigente.
     */
    @Transactional(readOnly = true)
    public void requireGranted(final Integer studentId) {
        if (summary(studentId).status() != ConsentStatus.GRANTED) {
            throw new ConsentRequiredException(
                    "El estudiante no tiene autorizacion vigente para el tratamiento de datos biometricos");
        }
    }

    /**
     * Borra las huellas del estudiante y marca revocada la autorizacion vigente. El estudiante se conserva.
     */
    @Transactional
    public ConsentSummaryDto revoke(final Integer studentId, final String revokedByUsername) {
        Student student = findStudent(studentId);
        fingerprintRepository.deleteByIdUser(student.getIdUser());
        consentRepository.findFirstByStudentIdOrderByIdDesc(studentId)
                .filter(consent -> consent.getRevokedAt() == null)
                .ifPresent(consent -> {
                    consent.setRevokedAt(Instant.now());
                    consent.setRevokedBy(findUser(revokedByUsername));
                });
        log.info("Datos biometricos del estudiante {} eliminados por {}", studentId, revokedByUsername);
        return summary(studentId);
    }

    @Transactional(readOnly = true)
    public ConsentSummaryDto summary(final Integer studentId) {
        return consentRepository.findFirstByStudentIdOrderByIdDesc(studentId)
                .map(consent -> new ConsentSummaryDto(
                        status(consent),
                        consent.getGuardianName(),
                        consent.getPolicyVersion(),
                        consent.getDecidedAt(),
                        consent.getRevokedAt()
                ))
                .orElseGet(ConsentSummaryDto::none);
    }

    private ConsentStatus status(final BiometricConsent consent) {
        if (consent.getRevokedAt() != null) {
            return ConsentStatus.REVOKED;
        }
        return consent.getDecision() == ConsentDecision.GRANTED ? ConsentStatus.GRANTED : ConsentStatus.DENIED;
    }

    private Student findStudent(final Integer studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro el estudiante"));
    }

    private com.scoolfy.api.registry.persistence.entity.User findUser(final String username) {
        return Optional.ofNullable(username).flatMap(userRepository::findByUsername).orElse(null);
    }
}
