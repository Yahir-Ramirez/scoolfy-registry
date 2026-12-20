package com.scoolfy.api.registry.access.application.port.in;

import com.scoolfy.api.registry.access.application.dto.StudentLookupDto;
import com.scoolfy.api.registry.access.domain.model.request.ManualCheckInRequest;
import com.scoolfy.api.registry.access.domain.model.response.AccessCheckInResponse;

import java.util.List;

public interface ManualCheckInIncoming {
    AccessCheckInResponse manualCheckIn(ManualCheckInRequest request, String recordedByUsername);

    List<StudentLookupDto> searchStudents(String query);
}
