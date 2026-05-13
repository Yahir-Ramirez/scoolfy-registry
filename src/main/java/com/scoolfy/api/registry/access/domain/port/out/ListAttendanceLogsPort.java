package com.scoolfy.api.registry.access.domain.port.out;

import com.scoolfy.api.registry.access.application.dto.AttendancePageResponse;
import com.scoolfy.api.registry.access.domain.model.AccessStatus;

import java.time.LocalDate;
import java.util.List;

public interface ListAttendanceLogsPort {
    AttendancePageResponse listAttendance(
            LocalDate date,
            List<String> grades,
            List<String> groups,
            List<AccessStatus> statuses,
            String sortBy,
            String sortDir,
            int page,
            int size
    );
}
