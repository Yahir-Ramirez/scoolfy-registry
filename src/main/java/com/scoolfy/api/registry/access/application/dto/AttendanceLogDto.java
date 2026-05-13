package com.scoolfy.api.registry.access.application.dto;

import java.time.Instant;

public record AttendanceLogDto(
        String id,
        String studentId,
        StudentSnapshotDto studentSnapshot,
        Instant arrived,
        String timing
) {
}
