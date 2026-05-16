package com.scoolfy.api.registry.access.application.service;

import com.scoolfy.api.registry.access.application.dto.AttendancePageResponse;
import com.scoolfy.api.registry.access.application.dto.AttendanceHistoryEntryDto;
import com.scoolfy.api.registry.access.application.port.in.AccessCheckInIncoming;
import com.scoolfy.api.registry.access.application.port.in.GetStudentAttendanceHistoryIncoming;
import com.scoolfy.api.registry.access.application.port.in.ListAttendanceLogsIncoming;
import com.scoolfy.api.registry.access.domain.model.AccessStatus;
import com.scoolfy.api.registry.access.domain.model.request.AccessCheckInRequest;
import com.scoolfy.api.registry.access.domain.model.response.AccessCheckInResponse;
import com.scoolfy.api.registry.access.domain.port.out.AccessCheckInPort;
import com.scoolfy.api.registry.access.domain.port.out.GetStudentAttendanceHistoryPort;
import com.scoolfy.api.registry.access.domain.port.out.ListAttendanceLogsPort;
import com.scoolfy.api.registry.constant.Constant;
import com.scoolfy.api.registry.domain.error.ResourceNotFoundException;
import com.scoolfy.api.registry.persistence.entity.Campus;
import com.scoolfy.api.registry.persistence.entity.Grade;
import com.scoolfy.api.registry.persistence.entity.Student;
import com.scoolfy.api.registry.persistence.entity.User;
import com.scoolfy.api.registry.util.FingerPrintMatcherUtil;
import com.scoolfy.api.registry.util.FingerprintMatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccessService implements AccessCheckInIncoming, ListAttendanceLogsIncoming, GetStudentAttendanceHistoryIncoming {

    private static final ZoneId ACCESS_ZONE = ZoneId.of("America/Bogota");
    private static final int ON_TIME_TOLERANCE_MINUTES = 15;

    private final AccessCheckInPort accessCheckInPort;
    private final ListAttendanceLogsPort listAttendanceLogsPort;
    private final GetStudentAttendanceHistoryPort getStudentAttendanceHistoryPort;
    private final FingerprintMatchService fingerprintMatchService;

    @Override
    @Transactional
    public AccessCheckInResponse checkIn(final AccessCheckInRequest request) {
        byte[] capturedTemplate = FingerPrintMatcherUtil.extractTemplate(decodeBase64Png(request.fingerprintSample()));
        Integer studentId = fingerprintMatchService.identify(
                        capturedTemplate,
                        accessCheckInPort.loadConsolidatedCandidates(request.grade(), request.group())
                )
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro coincidencia biometrica"));

        Student student = accessCheckInPort.findStudent(studentId);
        Campus campus = accessCheckInPort.findCampus(request.campusId());
        Grade grade = student.getGradeGroup();
        User user = student.getIdUser();

        Instant entryTime = Instant.now();
        LocalTime expectedTime = grade.getDefaultEntryTime() == null
                ? Constant.DEFAULT_ENTRY_TIME
                : grade.getDefaultEntryTime();
        AccessStatus status = resolveStatus(LocalTime.ofInstant(entryTime, ACCESS_ZONE), expectedTime);

        accessCheckInPort.saveLog(student, campus, entryTime, expectedTime, status);

        return new AccessCheckInResponse(
                student.getId(),
                fullName(user),
                grade.getGradeUnit(),
                grade.getGroupUnit(),
                entryTime,
                expectedTime,
                status
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AttendancePageResponse listAttendance(
            final LocalDate date,
            final List<String> grades,
            final List<String> groups,
            final List<String> timing,
            final String sortBy,
            final String sortDir,
            final int page,
            final int size
    ) {
        LocalDate safeDate = date != null ? date : LocalDate.now(ACCESS_ZONE);
        List<String> safeGrades = (grades == null || grades.isEmpty()) ? null : grades;
        List<String> safeGroups = (groups == null || groups.isEmpty()) ? null : groups;
        List<AccessStatus> safeStatuses = mapTiming(timing);
        String safeSortBy = "name".equalsIgnoreCase(sortBy) ? "name" : "time";
        String safeSortDir = "asc".equalsIgnoreCase(sortDir) ? "asc" : "desc";
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 200);

        return listAttendanceLogsPort.listAttendance(
                safeDate,
                safeGrades,
                safeGroups,
                safeStatuses,
                safeSortBy,
                safeSortDir,
                safePage,
                safeSize
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceHistoryEntryDto> getHistory(final Integer studentId, final int days, final int limit) {
        int safeDays = Math.max(days, 1);
        int safeLimit = Math.min(Math.max(limit, 1), 100);

        accessCheckInPort.findStudent(studentId);

        return getStudentAttendanceHistoryPort.getHistory(studentId, safeDays, safeLimit);
    }

    private AccessStatus resolveStatus(final LocalTime entryTime, final LocalTime expectedTime) {
        if (entryTime.isBefore(expectedTime.minusMinutes(ON_TIME_TOLERANCE_MINUTES))) {
            return AccessStatus.EARLY;
        }
        if (entryTime.isAfter(expectedTime.plusMinutes(ON_TIME_TOLERANCE_MINUTES))) {
            return AccessStatus.LATE;
        }
        return AccessStatus.ON_TIME;
    }

    private String fullName(final User user) {
        return String.join(" ",
                user.getFirstName(),
                nullable(user.getSecondName()),
                user.getFirstLastName(),
                nullable(user.getSecondLastName())
        ).replaceAll("\\s+", " ").trim();
    }

    private String nullable(final String value) {
        return value == null ? "" : value;
    }

    private byte[] decodeBase64Png(final String value) {
        String content = value.contains(",") ? value.substring(value.indexOf(',') + 1) : value;
        return Base64.getDecoder().decode(content);
    }

    private List<AccessStatus> mapTiming(final List<String> timing) {
        if (timing == null || timing.isEmpty()) {
            return null;
        }

        boolean wantsOnTime = timing.stream().anyMatch(value -> "ontime".equalsIgnoreCase(value));
        boolean wantsLate = timing.stream().anyMatch(value -> "late".equalsIgnoreCase(value));
        if (wantsOnTime == wantsLate) {
            return null;
        }

        List<AccessStatus> statuses = new ArrayList<>();
        if (wantsOnTime) {
            statuses.add(AccessStatus.ON_TIME);
            statuses.add(AccessStatus.EARLY);
        }
        if (wantsLate) {
            statuses.add(AccessStatus.LATE);
        }
        return statuses;
    }
}
