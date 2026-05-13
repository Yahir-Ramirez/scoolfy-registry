package com.scoolfy.api.registry.application.service;

import com.scoolfy.api.registry.application.command.RegisterStudentCommand;
import com.scoolfy.api.registry.application.dto.RegistrySummaryDto;
import com.scoolfy.api.registry.application.dto.RegisteredStudentDto;
import com.scoolfy.api.registry.application.port.in.GetRegistrySummaryIncoming;
import com.scoolfy.api.registry.application.port.in.RegisterStudentIncoming;
import com.scoolfy.api.registry.domain.port.out.GetRegistrySummaryPort;
import com.scoolfy.api.registry.domain.port.out.RegisterStudentPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegistryService implements RegisterStudentIncoming, GetRegistrySummaryIncoming {

    private final RegisterStudentPort registerStudentPort;
    private final GetRegistrySummaryPort getRegistrySummaryPort;

    /**
     * {@inheritDoc}
    **/
    @Override
    public RegisteredStudentDto registerStudent(RegisterStudentCommand request) {
        return registerStudentPort.registerStudent(request);
    }

    @Override
    public RegistrySummaryDto getSummary() {
        return getRegistrySummaryPort.getSummary();
    }
}
