package com.scoolfy.api.registry.access.infrastructure.web.controller;

import com.scoolfy.api.registry.access.application.dto.AttendanceHistoryEntryDto;
import com.scoolfy.api.registry.access.application.dto.AttendancePageResponse;
import com.scoolfy.api.registry.access.application.dto.StudentLookupDto;
import com.scoolfy.api.registry.access.application.port.in.AccessCheckInIncoming;
import com.scoolfy.api.registry.access.application.port.in.ManualCheckInIncoming;
import com.scoolfy.api.registry.access.domain.model.EntryMethod;
import com.scoolfy.api.registry.access.domain.model.request.ManualCheckInRequest;
import org.springframework.security.core.Authentication;
import com.scoolfy.api.registry.access.application.port.in.GetStudentAttendanceHistoryIncoming;
import com.scoolfy.api.registry.access.application.port.in.ListAttendanceLogsIncoming;
import com.scoolfy.api.registry.access.domain.model.request.AccessCheckInRequest;
import com.scoolfy.api.registry.access.domain.model.response.AccessCheckInResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/access")
@RequiredArgsConstructor
public class AccessController {

    private final AccessCheckInIncoming accessCheckInIncoming;
    private final ManualCheckInIncoming manualCheckInIncoming;
    private final ListAttendanceLogsIncoming listAttendanceLogsIncoming;
    private final GetStudentAttendanceHistoryIncoming getStudentAttendanceHistoryIncoming;

    @PostMapping(value = "/check-in", consumes = "application/json")
    public ResponseEntity<AccessCheckInResponse> checkIn(@Valid @RequestBody final AccessCheckInRequest request) {
        return ResponseEntity.ok(accessCheckInIncoming.checkIn(request));
    }

    @PostMapping(value = "/manual-check-in", consumes = "application/json")
    public ResponseEntity<AccessCheckInResponse> manualCheckIn(
            @Valid @RequestBody final ManualCheckInRequest request,
            final Authentication authentication
    ) {
        return ResponseEntity.ok(manualCheckInIncoming.manualCheckIn(request, authentication.getName()));
    }

    @GetMapping("/students/search")
    public ResponseEntity<List<StudentLookupDto>> searchStudents(@RequestParam("q") final String query) {
        return ResponseEntity.ok(manualCheckInIncoming.searchStudents(query));
    }

    @GetMapping("/logs")
    public ResponseEntity<AttendancePageResponse> listLogs(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate date,
            @RequestParam(required = false) final List<String> grades,
            @RequestParam(required = false) final List<String> groups,
            @RequestParam(required = false) final List<String> timing,
            @RequestParam(required = false) final EntryMethod method,
            @RequestParam(defaultValue = "time") final String sortBy,
            @RequestParam(defaultValue = "desc") final String sortDir,
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "50") final int size
    ) {
        return ResponseEntity.ok(listAttendanceLogsIncoming.listAttendance(
                date,
                grades,
                groups,
                timing,
                method,
                sortBy,
                sortDir,
                page,
                size
        ));
    }

    @GetMapping("/logs/student/{studentId}")
    public ResponseEntity<List<AttendanceHistoryEntryDto>> getStudentHistory(
            @PathVariable final Integer studentId,
            @RequestParam(defaultValue = "7") final int days,
            @RequestParam(defaultValue = "10") final int limit
    ) {
        return ResponseEntity.ok(getStudentAttendanceHistoryIncoming.getHistory(studentId, days, limit));
    }
}
