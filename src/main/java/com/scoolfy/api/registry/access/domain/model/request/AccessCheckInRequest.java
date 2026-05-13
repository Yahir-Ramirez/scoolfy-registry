package com.scoolfy.api.registry.access.domain.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record AccessCheckInRequest(
        @NotBlank(message = "La muestra de huella es obligatoria")
        String fingerprintSample,

        @NotNull(message = "La sede es obligatoria")
        Integer campusId,

        @Pattern(regexp = "^(6|7|8|9|10|11)$", message = "El grado debe estar entre 6 y 11")
        String grade,

        @Pattern(regexp = "^[1-4]$", message = "El grupo debe estar entre 1 y 4")
        String group
) {
}
