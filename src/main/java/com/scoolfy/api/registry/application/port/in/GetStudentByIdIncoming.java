package com.scoolfy.api.registry.application.port.in;

import com.scoolfy.api.registry.domain.model.request.RegistryStudentRequest;

public interface GetStudentByIdIncoming {
    RegistryStudentRequest getById(Integer id);
}
