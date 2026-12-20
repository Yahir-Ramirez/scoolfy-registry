package com.scoolfy.api.registry.consent.web;

import com.scoolfy.api.registry.consent.application.BiometricConsentRequest;
import com.scoolfy.api.registry.consent.application.BiometricConsentService;
import com.scoolfy.api.registry.consent.application.ConsentSummaryDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Autorizacion biometrica de un estudiante ya registrado. Solo ADMIN (regla /registry/**).
 */
@RestController
@RequestMapping("/registry/{id}")
@RequiredArgsConstructor
public class BiometricConsentController {

    private final BiometricConsentService consentService;

    @GetMapping("/consent")
    public ResponseEntity<ConsentSummaryDto> get(@PathVariable final Integer id) {
        return ResponseEntity.ok(consentService.summary(id));
    }

    /**
     * Registra una nueva decision (por ejemplo, el acudiente autoriza despues del registro).
     */
    @PostMapping(value = "/consent", consumes = "application/json")
    public ResponseEntity<ConsentSummaryDto> record(@PathVariable final Integer id,
                                                    @Valid @RequestBody final BiometricConsentRequest request,
                                                    final Authentication authentication) {
        return ResponseEntity.ok(consentService.record(id, request, authentication.getName()));
    }

    /**
     * Revocacion: borra las huellas, conserva al estudiante y deja constancia de quien y cuando.
     */
    @DeleteMapping("/biometrics")
    public ResponseEntity<ConsentSummaryDto> revoke(@PathVariable final Integer id,
                                                    final Authentication authentication) {
        return ResponseEntity.ok(consentService.revoke(id, authentication.getName()));
    }
}
