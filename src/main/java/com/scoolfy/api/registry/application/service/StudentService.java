package com.scoolfy.api.registry.application.service;

import com.scoolfy.api.registry.consent.application.BiometricConsentService;

import com.scoolfy.api.registry.application.dto.PageResponse;
import com.scoolfy.api.registry.application.dto.RegisteredStudentDto;
import com.scoolfy.api.registry.application.dto.StudentDetailDto;
import com.scoolfy.api.registry.application.dto.StudentSummaryDto;
import com.scoolfy.api.registry.application.port.in.DeleteStudentIncoming;
import com.scoolfy.api.registry.application.port.in.GetAllStudentsIncoming;
import com.scoolfy.api.registry.application.port.in.GetStudentByIdIncoming;
import com.scoolfy.api.registry.application.port.in.UpdateStudentIncoming;
import com.scoolfy.api.registry.domain.model.request.RegistryStudentUpdateRequest;
import com.scoolfy.api.registry.domain.port.out.DeleteStudentPort;
import com.scoolfy.api.registry.domain.port.out.GetAllStudentsPort;
import com.scoolfy.api.registry.domain.port.out.GetStudentByIdPort;
import com.scoolfy.api.registry.domain.port.out.UpdateStudentPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService implements GetAllStudentsIncoming, GetStudentByIdIncoming, UpdateStudentIncoming, DeleteStudentIncoming {
    private final GetAllStudentsPort getAllStudentsPort;
    private final GetStudentByIdPort getStudentByIdPort;
    private final UpdateStudentPort updateStudentPort;
    private final DeleteStudentPort deleteStudentPort;
    private final BiometricConsentService consentService;

    @Override
    public PageResponse<StudentSummaryDto> getAll(
            final int page,
            final int size,
            final String search,
            final List<String> grades,
            final List<String> groups,
            final List<String> status,
            final String sortBy,
            final String sortDir
    ) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        int safePage = Math.max(page, 0);
        String safeSearch = (search == null || search.isBlank()) ? null : search.trim();
        List<String> safeGrades = (grades == null || grades.isEmpty()) ? null : grades;
        List<String> safeGroups = (groups == null || groups.isEmpty()) ? null : groups;

        Boolean activeFilter = null;
        if (status != null && !status.isEmpty()) {
            boolean wantActive = status.contains("active");
            boolean wantInactive = status.contains("inactive");
            if (wantActive ^ wantInactive) {
                activeFilter = wantActive;
            }
        }

        String safeSortBy = "nuip".equalsIgnoreCase(sortBy) ? "nuip" : "name";
        String safeSortDir = "desc".equalsIgnoreCase(sortDir) ? "desc" : "asc";

        return getAllStudentsPort.getAll(
                safePage,
                safeSize,
                safeSearch,
                safeGrades,
                safeGroups,
                activeFilter,
                safeSortBy,
                safeSortDir
        );
    }

    @Override
    public StudentDetailDto getById(final Integer id) {
        return getStudentByIdPort.getById(id).withConsent(consentService.summary(id));
    }

    @Override
    public RegisteredStudentDto update(final Integer id, final RegistryStudentUpdateRequest request) {
        if (request.fingerprints() != null && !request.fingerprints().isEmpty()) {
            consentService.requireGranted(id);
        }
        return updateStudentPort.update(id, request);
    }

    @Override
    public void delete(final Integer id) {
        deleteStudentPort.delete(id);
    }
}
