package com.scoolfy.api.registry.access.domain.port.out;

import com.scoolfy.api.registry.access.application.dto.AttendanceHistoryEntryDto;

import java.util.List;

public interface GetStudentAttendanceHistoryPort {
    List<AttendanceHistoryEntryDto> getHistory(Integer studentId, int days, int limit);
}
