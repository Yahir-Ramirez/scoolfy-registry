package com.scoolfy.api.registry.domain.port.out;

import com.scoolfy.api.registry.application.command.RegisterStudentCommand;
import com.scoolfy.api.registry.application.dto.RegisteredStudentDto;

public interface RegisterStudentPort {

    RegisteredStudentDto registerStudent(RegisterStudentCommand request);
}
