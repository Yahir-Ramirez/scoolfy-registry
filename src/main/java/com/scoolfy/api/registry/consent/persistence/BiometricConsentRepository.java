package com.scoolfy.api.registry.consent.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BiometricConsentRepository extends JpaRepository<BiometricConsent, Long> {

    Optional<BiometricConsent> findFirstByStudentIdOrderByIdDesc(Integer studentId);
}
