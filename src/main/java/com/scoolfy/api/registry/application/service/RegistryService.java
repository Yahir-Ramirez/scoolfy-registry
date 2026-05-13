package com.scoolfy.api.registry.application.service;

import com.scoolfy.api.registry.application.command.RegisterStudentCommand;
import com.scoolfy.api.registry.application.dto.RegisteredStudentDto;
import com.scoolfy.api.registry.application.port.in.RegisterStudentIncoming;
import com.scoolfy.api.registry.domain.port.out.RegisterStudentPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegistryService implements RegisterStudentIncoming {

    private final RegisterStudentPort registerStudentPort;

    /**
     * {@inheritDoc}
    **/
    @Override
    public RegisteredStudentDto registerStudent(RegisterStudentCommand request) {
        return registerStudentPort.registerStudent(request);
    }
}
