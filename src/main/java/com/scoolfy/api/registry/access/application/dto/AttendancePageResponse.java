package com.scoolfy.api.registry.access.application.dto;

import java.util.List;

public record AttendancePageResponse(
        List<AttendanceLogDto> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        long ontime,
        long late
) {
}
