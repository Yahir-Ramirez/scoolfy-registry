package com.scoolfy.api.registry.access.domain.model.request;

import com.scoolfy.api.registry.access.domain.model.ManualEntryReason;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ManualCheckInRequest(
        @NotNull(message = "El estudiante es obligatorio")
        Integer studentId,

        @NotNull(message = "La sede es obligatoria")
        Integer campusId,

        @NotNull(message = "El motivo es obligatorio")
        ManualEntryReason reason,

        @Size(max = 255, message = "La nota no puede superar 255 caracteres")
        String note
) {
    @AssertTrue(message = "La nota es obligatoria cuando el motivo es OTRO")
    public boolean isNoteValid() {
        return reason != ManualEntryReason.OTRO || (note != null && !note.isBlank());
    }
}
