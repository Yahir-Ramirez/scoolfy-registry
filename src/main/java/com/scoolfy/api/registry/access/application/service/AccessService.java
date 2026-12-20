package com.scoolfy.api.registry.access.application.service;

import com.scoolfy.api.registry.access.application.dto.AttendancePageResponse;
import com.scoolfy.api.registry.access.application.dto.StudentLookupDto;
import com.scoolfy.api.registry.access.application.port.in.ManualCheckInIncoming;
import com.scoolfy.api.registry.access.domain.model.CheckInResult;
import com.scoolfy.api.registry.access.domain.model.EntryMethod;
import com.scoolfy.api.registry.access.domain.model.ManualEntryReason;
import com.scoolfy.api.registry.access.domain.model.request.ManualCheckInRequest;
import com.scoolfy.api.registry.access.persistence.entity.AccessLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import java.time.Clock;
import java.util.Optional;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

@Service
public class AccessService implements AccessCheckInIncoming, ManualCheckInIncoming, ListAttendanceLogsIncoming,
        GetStudentAttendanceHistoryIncoming {

    private static final ZoneId ACCESS_ZONE = ZoneId.of("America/Bogota");
    private static final int ON_TIME_TOLERANCE_MINUTES = 15;
    private static final int MIN_SEARCH_LENGTH = 3;
    private static final int MAX_SEARCH_RESULTS = 20;

    private final double threshold;
    private final AccessCheckInPort accessCheckInPort;
    private final ListAttendanceLogsPort listAttendanceLogsPort;
    private final GetStudentAttendanceHistoryPort getStudentAttendanceHistoryPort;
    private final Clock clock;


    @Autowired
    public AccessService(@Value("${scoolfy.registry.biometric-threshold}") double threshold,
                         AccessCheckInPort accessCheckInPort, ListAttendanceLogsPort listAttendanceLogsPort,
                         GetStudentAttendanceHistoryPort getStudentAttendanceHistoryPort) {
        this(threshold, accessCheckInPort, listAttendanceLogsPort, getStudentAttendanceHistoryPort, Clock.systemUTC());
    }

    AccessService(final double threshold,
                  final AccessCheckInPort accessCheckInPort, final ListAttendanceLogsPort listAttendanceLogsPort,
                  final GetStudentAttendanceHistoryPort getStudentAttendanceHistoryPort, final Clock clock) {
        this.clock = clock;
        this.threshold = threshold;
        this.accessCheckInPort = accessCheckInPort;
        this.listAttendanceLogsPort = listAttendanceLogsPort;
        this.getStudentAttendanceHistoryPort = getStudentAttendanceHistoryPort;
    }

    @Override
    @Transactional
    public AccessCheckInResponse checkIn(final AccessCheckInRequest request) {
        byte[] capturedTemplate = FingerPrintMatcherUtil.extractTemplate(decodeBase64Png(request.fingerprintSample()));
        Integer studentId = FingerPrintMatcherUtil.identifyFingerprint(
                        capturedTemplate,
                        accessCheckInPort.loadConsolidatedCandidates(request.grade(), request.group()),
                        threshold
                )
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro coincidencia biometrica"));

        return registerEntry(studentId, request.campusId(), EntryMethod.BIOMETRIC, null, null, null);
    }

    @Override
    @Transactional
    public AccessCheckInResponse manualCheckIn(final ManualCheckInRequest request, final String recordedByUsername) {
        User recordedBy = accessCheckInPort.findUserByUsername(recordedByUsername);
        String note = request.note() == null || request.note().isBlank() ? null : request.note().trim();
        return registerEntry(request.studentId(), request.campusId(), EntryMethod.MANUAL, recordedBy,
                request.reason(), note);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentLookupDto> searchStudents(final String query) {
        String safeQuery = query == null ? "" : query.trim();
        if (safeQuery.length() < MIN_SEARCH_LENGTH) {
            return List.of();
        }
        return accessCheckInPort.searchActiveStudents(safeQuery, MAX_SEARCH_RESULTS)
                .stream()
                .map(student -> new StudentLookupDto(
                        student.getId(),
                        fullName(student.getIdUser()),
                        student.getGradeGroup().getGradeUnit(),
                        student.getGradeGroup().getGroupUnit(),
                        last4(student.getIdUser().getIdentification()),
                        accessCheckInPort.hasBiometric(student.getIdUser())
                ))
                .toList();
    }

    /**
     * Registra el ingreso del dia o devuelve el ya existente. La restriccion unica
     * (estudiante, fecha) cubre lecturas simultaneas que pasen la consulta previa.
     */
    private AccessCheckInResponse registerEntry(
            final Integer studentId,
            final Integer campusId,
            final EntryMethod method,
            final User recordedBy,
            final ManualEntryReason reason,
            final String note
    ) {
        Student student = accessCheckInPort.findStudent(studentId);
        Instant entryTime = Instant.now(clock);
        LocalDate today = LocalDate.ofInstant(entryTime, ACCESS_ZONE);

        Optional<AccessLog> existing = accessCheckInPort.findEntry(studentId, today);
        if (existing.isPresent()) {
            return toResponse(CheckInResult.ALREADY_REGISTERED, student, existing.get());
        }

        Campus campus = accessCheckInPort.findCampus(campusId);
        Grade grade = student.getGradeGroup();
        LocalTime expectedTime = grade.getDefaultEntryTime() == null
                ? Constant.DEFAULT_ENTRY_TIME
                : grade.getDefaultEntryTime();

        AccessLog log = new AccessLog();
        log.setStudent(student);
        log.setCampus(campus);
        log.setEntryTime(entryTime);
        log.setEntryDate(today);
        log.setExpectedTime(expectedTime);
        log.setStatus(resolveStatus(LocalTime.ofInstant(entryTime, ACCESS_ZONE), expectedTime));
        log.setMethod(method);
        log.setRecordedBy(recordedBy);
        log.setManualReason(reason);
        log.setNote(note);

        try {
            return toResponse(CheckInResult.REGISTERED, student, accessCheckInPort.saveLog(log));
        } catch (DataIntegrityViolationException ex) {
            return accessCheckInPort.findCommittedEntry(studentId, today)
                    .map(first -> toResponse(CheckInResult.ALREADY_REGISTERED, student, first))
                    .orElseThrow(() -> ex);
        }
    }

    private AccessCheckInResponse toResponse(final CheckInResult result, final Student student, final AccessLog log) {
        Grade grade = student.getGradeGroup();
        return new AccessCheckInResponse(
                result,
                student.getId(),
                fullName(student.getIdUser()),
                grade.getGradeUnit(),
                grade.getGroupUnit(),
                log.getEntryTime(),
                log.getExpectedTime(),
                log.getStatus(),
                log.getMethod()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AttendancePageResponse listAttendance(
            final LocalDate date,
            final List<String> grades,
            final List<String> groups,
            final List<String> timing,
            final EntryMethod method,
            final String sortBy,
            final String sortDir,
            final int page,
            final int size
    ) {
        LocalDate safeDate = date != null ? date : LocalDate.now(ACCESS_ZONE);
        List<String> safeGrades = (grades == null || grades.isEmpty()) ? null : grades;
        List<String> safeGroups = (groups == null || groups.isEmpty()) ? null : groups;
        List<AccessStatus> mappedStatuses = mapTiming(timing);
        // Lista vacia = sin filtro; un IN () vacio en JPQL no devolveria filas.
        List<AccessStatus> safeStatuses = mappedStatuses.isEmpty() ? null : mappedStatuses;
        String safeSortBy = "name".equalsIgnoreCase(sortBy) ? "name" : "time";
        String safeSortDir = "asc".equalsIgnoreCase(sortDir) ? "asc" : "desc";
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, Math.max(size, 1), 200);

        return listAttendanceLogsPort.listAttendance(
                safeDate,
                safeGrades,
                safeGroups,
                safeStatuses,
                method,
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
        int safeLimit = Math.clamp(limit, Math.max(limit, 1), 100);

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

    private String last4(final String identification) {
        if (identification == null || identification.isBlank()) {
            return "";
        }
        String trimmed = identification.trim();
        return trimmed.length() <= 4 ? trimmed : trimmed.substring(trimmed.length() - 4);
    }

    private byte[] decodeBase64Png(final String value) {
        String content = value.contains(",") ? value.substring(value.indexOf(',') + 1) : value;
        return Base64.getDecoder().decode(content);
    }

    private List<AccessStatus> mapTiming(final List<String> timing) {
        if (timing == null || timing.isEmpty()) {
            return Collections.emptyList();
        }

        boolean wantsOnTime = timing.stream().anyMatch("ontime"::equalsIgnoreCase);
        boolean wantsLate = timing.stream().anyMatch("late"::equalsIgnoreCase);
        if (wantsOnTime == wantsLate) {
            return Collections.emptyList();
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
