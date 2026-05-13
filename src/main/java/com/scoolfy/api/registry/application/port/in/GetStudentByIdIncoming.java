package com.scoolfy.api.registry.application.port.in;

import com.scoolfy.api.registry.application.dto.StudentDetailDto;

public interface GetStudentByIdIncoming {
    StudentDetailDto getById(Integer id);
}
