package com.scoolfy.api.registry.domain.model.request;

import com.scoolfy.api.registry.consent.application.BiometricConsentRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

public record RegistryStudentRequest(
        @NonNull
        @NotBlank(message = "El primer nombre es obligatorio")
        String firstName,
        String secondName,

        @NonNull
        @NotBlank(message = "El primer apellido es obligatorio")
        String firstLastName,
        String secondLastName,

        @NonNull
        @NotBlank(message = "La identificación es obligatoria")
        @Pattern(regexp = "^\\d{9,11}$", message = "La identificacion debe tener 9-11 digitos")
        String idStudent,

        @NonNull
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no es valido")
        String email,

        @NonNull
        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "^[+()\\-\\s\\d]+$", message = "El teléfono contiene caracteres inválidos")
        String phone,

        @NonNull
        @NotBlank(message = "El grado es obligatorio")
        @Pattern(regexp = "^(6|7|8|9|10|11)$", message = "El grado debe estar entre 6 y 11")
        String grade,

        @NonNull
        @NotBlank(message = "El grupo es obligatorio")
        @Pattern(regexp = "^[1-4]$", message = "El grupo debe estar entre 1 y 4")
        String group,

        @Size(max = 3, message = "Se permiten como maximo 3 huellas")
        @Valid
        List<FingerprintCapture> fingerprints,

        /*
         * Autorizacion del tratamiento de la huella. Si falta, se responde 422 CONSENT_REQUIRED.
         */
        @Valid
        BiometricConsentRequest consent
) {
}
