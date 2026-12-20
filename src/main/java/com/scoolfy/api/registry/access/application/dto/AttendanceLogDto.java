package com.scoolfy.api.registry.access.application.dto;

import com.scoolfy.api.registry.access.domain.model.EntryMethod;
import com.scoolfy.api.registry.access.domain.model.ManualEntryReason;

import java.time.Instant;

public record AttendanceLogDto(
        String id,
        String studentId,
        StudentSnapshotDto studentSnapshot,
        Instant arrived,
        String timing,
        EntryMethod method,
        ManualEntryReason manualReason,
        String recordedBy
) {
}
