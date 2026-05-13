package com.scoolfy.api.registry.application.service;

import com.scoolfy.api.registry.application.dto.PageResponse;
import com.scoolfy.api.registry.application.dto.RegisteredStudentDto;
import com.scoolfy.api.registry.application.port.in.DeleteStudentIncoming;
import com.scoolfy.api.registry.application.port.in.GetAllStudentsIncoming;
import com.scoolfy.api.registry.application.port.in.GetStudentByIdIncoming;
import com.scoolfy.api.registry.application.port.in.UpdateStudentIncoming;
import com.scoolfy.api.registry.domain.model.request.RegistryStudentRequest;
import com.scoolfy.api.registry.domain.model.request.RegistryStudentUpdateRequest;
import com.scoolfy.api.registry.domain.port.out.DeleteStudentPort;
import com.scoolfy.api.registry.domain.port.out.GetAllStudentsPort;
import com.scoolfy.api.registry.domain.port.out.GetStudentByIdPort;
import com.scoolfy.api.registry.domain.port.out.UpdateStudentPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StudentService implements GetAllStudentsIncoming, GetStudentByIdIncoming, UpdateStudentIncoming, DeleteStudentIncoming {
    private final GetAllStudentsPort getAllStudentsPort;
    private final GetStudentByIdPort getStudentByIdPort;
    private final UpdateStudentPort updateStudentPort;
    private final DeleteStudentPort deleteStudentPort;

    @Override
    public PageResponse<RegistryStudentRequest> getAll(final int page, final int size, final String search) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        int safePage = Math.max(page, 0);
        String safeSearch = (search == null || search.isBlank()) ? null : search.trim();
        return getAllStudentsPort.getAll(safePage, safeSize, safeSearch);
    }

    @Override
    public RegistryStudentRequest getById(final Integer id) {
        return getStudentByIdPort.getById(id);
    }

    @Override
    public RegisteredStudentDto update(final Integer id, final RegistryStudentUpdateRequest request) {
        return updateStudentPort.update(id, request);
    }

    @Override
    public void delete(final Integer id) {
        deleteStudentPort.delete(id);
    }
}
