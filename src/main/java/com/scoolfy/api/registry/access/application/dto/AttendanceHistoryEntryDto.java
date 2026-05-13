package com.scoolfy.api.registry.access.application.dto;

import java.time.Instant;
import java.time.LocalDate;

public record AttendanceHistoryEntryDto(LocalDate date, EntryDto entry) {
    public record EntryDto(Instant arrived, String timing) {
    }
}
