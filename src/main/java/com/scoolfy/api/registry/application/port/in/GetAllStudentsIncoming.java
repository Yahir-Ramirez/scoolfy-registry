package com.scoolfy.api.registry.application.port.in;

import com.scoolfy.api.registry.application.dto.PageResponse;
import com.scoolfy.api.registry.domain.model.request.RegistryStudentRequest;

public interface GetAllStudentsIncoming {
    PageResponse<RegistryStudentRequest> getAll(int page, int size, String search);
}
