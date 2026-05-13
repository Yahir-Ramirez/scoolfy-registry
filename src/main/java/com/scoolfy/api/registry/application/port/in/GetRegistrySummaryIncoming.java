package com.scoolfy.api.registry.application.port.in;

import com.scoolfy.api.registry.application.dto.RegistrySummaryDto;

public interface GetRegistrySummaryIncoming {
    RegistrySummaryDto getSummary();
}
