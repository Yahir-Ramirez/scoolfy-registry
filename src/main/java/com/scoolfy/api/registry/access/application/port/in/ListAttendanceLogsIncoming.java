package com.scoolfy.api.registry.access.application.port.in;

import com.scoolfy.api.registry.access.application.dto.AttendancePageResponse;

import com.scoolfy.api.registry.access.domain.model.EntryMethod;

import java.time.LocalDate;
import java.util.List;

public interface ListAttendanceLogsIncoming {
    AttendancePageResponse listAttendance(
            LocalDate date,
            List<String> grades,
            List<String> groups,
            List<String> timing,
            EntryMethod method,
            String sortBy,
            String sortDir,
            int page,
            int size
    );
}
