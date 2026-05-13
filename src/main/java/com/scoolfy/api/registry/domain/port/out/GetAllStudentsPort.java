package com.scoolfy.api.registry.domain.port.out;

import com.scoolfy.api.registry.application.dto.PageResponse;
import com.scoolfy.api.registry.domain.model.request.RegistryStudentRequest;

public interface GetAllStudentsPort {
    PageResponse<RegistryStudentRequest> getAll(int page, int size, String search);
}
