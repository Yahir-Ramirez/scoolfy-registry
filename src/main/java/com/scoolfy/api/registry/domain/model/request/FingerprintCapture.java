package com.scoolfy.api.registry.domain.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FingerprintCapture {
    @NotBlank
    private String finger;

    @NotEmpty
    @Size(min = 2, max = 2)
    private List<String> samples;
}
