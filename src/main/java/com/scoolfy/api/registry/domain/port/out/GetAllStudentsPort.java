package com.scoolfy.api.registry.domain.port.out;

import com.scoolfy.api.registry.application.dto.PageResponse;
import com.scoolfy.api.registry.application.dto.StudentSummaryDto;

import java.util.List;

public interface GetAllStudentsPort {
    PageResponse<StudentSummaryDto> getAll(
            int page,
            int size,
            String search,
            List<String> grades,
            List<String> groups,
            Boolean active,
            String sortBy,
            String sortDir
    );
}
