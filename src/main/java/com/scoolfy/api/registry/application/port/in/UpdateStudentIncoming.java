package com.scoolfy.api.registry.application.port.in;

import com.scoolfy.api.registry.application.dto.RegisteredStudentDto;
import com.scoolfy.api.registry.domain.model.request.RegistryStudentUpdateRequest;

public interface UpdateStudentIncoming {
    RegisteredStudentDto update(Integer id, RegistryStudentUpdateRequest request);
}
