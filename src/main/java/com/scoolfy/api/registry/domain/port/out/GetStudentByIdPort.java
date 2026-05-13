package com.scoolfy.api.registry.domain.port.out;

import com.scoolfy.api.registry.application.dto.StudentDetailDto;

public interface GetStudentByIdPort {
    StudentDetailDto getById(Integer id);
}
