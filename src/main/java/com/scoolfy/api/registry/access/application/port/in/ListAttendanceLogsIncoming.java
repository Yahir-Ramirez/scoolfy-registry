package com.scoolfy.api.registry.access.application.port.in;

import com.scoolfy.api.registry.access.application.dto.AttendancePageResponse;

import java.time.LocalDate;
import java.util.List;

public interface ListAttendanceLogsIncoming {
    AttendancePageResponse listAttendance(
            LocalDate date,
            List<String> grades,
            List<String> groups,
            List<String> timing,
            String sortBy,
            String sortDir,
            int page,
            int size
    );
}
