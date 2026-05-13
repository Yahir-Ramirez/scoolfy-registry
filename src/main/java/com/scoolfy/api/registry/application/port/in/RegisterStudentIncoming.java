package com.scoolfy.api.registry.application.port.in;

import com.scoolfy.api.registry.application.command.RegisterStudentCommand;
import com.scoolfy.api.registry.application.dto.RegisteredStudentDto;

@FunctionalInterface
public interface RegisterStudentIncoming {

    RegisteredStudentDto registerStudent(RegisterStudentCommand request);

}
