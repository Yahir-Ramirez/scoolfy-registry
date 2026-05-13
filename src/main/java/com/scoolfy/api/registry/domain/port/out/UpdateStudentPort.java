package com.scoolfy.api.registry.domain.port.out;

import com.scoolfy.api.registry.application.dto.RegisteredStudentDto;
import com.scoolfy.api.registry.domain.model.request.RegistryStudentUpdateRequest;

public interface UpdateStudentPort {
    RegisteredStudentDto update(Integer id, RegistryStudentUpdateRequest request);
}
