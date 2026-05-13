package com.scoolfy.api.registry.application.port.in;

import com.scoolfy.api.registry.application.dto.PageResponse;
import com.scoolfy.api.registry.application.dto.StudentSummaryDto;

import java.util.List;

public interface GetAllStudentsIncoming {
    PageResponse<StudentSummaryDto> getAll(
            int page,
            int size,
            String search,
            List<String> grades,
            List<String> groups,
            List<String> status,
            String sortBy,
            String sortDir
    );
}
