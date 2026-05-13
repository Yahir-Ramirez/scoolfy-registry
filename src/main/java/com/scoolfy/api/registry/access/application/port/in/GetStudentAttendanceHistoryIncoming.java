package com.scoolfy.api.registry.access.application.port.in;

import com.scoolfy.api.registry.access.application.dto.AttendanceHistoryEntryDto;

import java.util.List;

public interface GetStudentAttendanceHistoryIncoming {
    List<AttendanceHistoryEntryDto> getHistory(Integer studentId, int days, int limit);
}
