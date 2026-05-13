package com.scoolfy.api.registry.access.application.port.in;

import com.scoolfy.api.registry.access.domain.model.request.AccessCheckInRequest;
import com.scoolfy.api.registry.access.domain.model.response.AccessCheckInResponse;

public interface AccessCheckInIncoming {
    AccessCheckInResponse checkIn(AccessCheckInRequest request);
}
