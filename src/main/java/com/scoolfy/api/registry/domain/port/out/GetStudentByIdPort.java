package com.scoolfy.api.registry.domain.port.out;

import com.scoolfy.api.registry.domain.model.request.RegistryStudentRequest;

public interface GetStudentByIdPort {
    RegistryStudentRequest getById(Integer id);
}
