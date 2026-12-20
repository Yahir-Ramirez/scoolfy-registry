package com.scoolfy.api.registry.consent.application;

import com.scoolfy.api.registry.consent.domain.ConsentChannel;
import com.scoolfy.api.registry.consent.domain.ConsentDecision;
import com.scoolfy.api.registry.consent.domain.GuardianRelationship;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Decision del titular o su representante legal sobre el tratamiento de la huella.
 */
public record BiometricConsentRequest(
        @NotNull(message = "La decision de autorizacion es obligatoria")
        ConsentDecision decision,

        @NotBlank(message = "El nombre de quien autoriza es obligatorio")
        @Size(max = 200)
        String guardianName,

        @NotBlank(message = "El tipo de documento de quien autoriza es obligatorio")
        @Pattern(regexp = "^(CC|CE|TI|PA|PPT)$", message = "Tipo de documento no valido")
        String guardianIdType,

        @NotBlank(message = "El documento de quien autoriza es obligatorio")
        @Pattern(regexp = "^[A-Za-z0-9-]{4,30}$", message = "El documento de quien autoriza no es valido")
        String guardianIdNumber,

        @NotNull(message = "El parentesco es obligatorio")
        GuardianRelationship guardianRelationship,

        @NotBlank(message = "La version de la politica es obligatoria")
        @Size(max = 20)
        String policyVersion,

        @NotNull(message = "El medio de la autorizacion es obligatorio")
        ConsentChannel channel,

        @Size(max = 100)
        String evidenceRef
) {
    @AssertTrue(message = "El numero del formato firmado es obligatorio cuando la autorizacion es en papel")
    public boolean isEvidenceValid() {
        return channel != ConsentChannel.PAPER || (evidenceRef != null && !evidenceRef.isBlank());
    }
}
