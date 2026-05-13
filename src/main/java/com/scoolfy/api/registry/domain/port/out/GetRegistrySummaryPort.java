package com.scoolfy.api.registry.domain.port.out;

import com.scoolfy.api.registry.application.dto.RegistrySummaryDto;

public interface GetRegistrySummaryPort {
    RegistrySummaryDto getSummary();
}
