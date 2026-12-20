package com.scoolfy.api.registry.access.persistence.adapter;

import com.machinezoo.sourceafis.FingerprintTemplate;
import com.scoolfy.api.registry.access.application.dto.AttendanceHistoryEntryDto;
import com.scoolfy.api.registry.access.application.dto.AttendanceLogDto;
import com.scoolfy.api.registry.access.application.dto.AttendancePageResponse;
import com.scoolfy.api.registry.access.application.dto.StudentSnapshotDto;
import com.scoolfy.api.registry.access.domain.model.AccessStatus;
import com.scoolfy.api.registry.access.domain.model.EntryMethod;
import com.scoolfy.api.registry.access.domain.port.out.AccessCheckInPort;
import com.scoolfy.api.registry.access.domain.port.out.GetStudentAttendanceHistoryPort;
import com.scoolfy.api.registry.access.domain.port.out.ListAttendanceLogsPort;
import com.scoolfy.api.registry.access.persistence.entity.AccessLog;
import com.scoolfy.api.registry.access.persistence.repository.AccessLogRepository;
import com.scoolfy.api.registry.domain.error.ResourceNotFoundException;
import com.scoolfy.api.registry.persistence.entity.Campus;
import com.scoolfy.api.registry.persistence.entity.Fingerprint;
import com.scoolfy.api.registry.persistence.entity.Grade;
import com.scoolfy.api.registry.persistence.entity.Student;
import com.scoolfy.api.registry.persistence.entity.User;
import com.scoolfy.api.registry.persistence.repository.CampusRepository;
import com.scoolfy.api.registry.persistence.repository.FingerprintRepository;
import com.scoolfy.api.registry.persistence.repository.GradeRepository;
import com.scoolfy.api.registry.persistence.repository.StudentRepository;
import com.scoolfy.api.registry.persistence.repository.UserRepository;
import com.scoolfy.api.registry.util.FingerPrintMatcherUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Repository
@RequiredArgsConstructor
public class AccessAdapter implements AccessCheckInPort, ListAttendanceLogsPort, GetStudentAttendanceHistoryPort {

    private static final ZoneId ACCESS_ZONE = ZoneId.of("America/Bogota");

    private final FingerprintRepository fingerprintRepository;
    private final StudentRepository studentRepository;
    private final GradeRepository gradeRepository;
    private final CampusRepository campusRepository;
    private final AccessLogRepository accessLogRepository;
    private final UserRepository userRepository;

    @Override
    public List<FingerPrintMatcherUtil.Subject> loadConsolidatedCandidates(final String grade, final String group) {
        List<Fingerprint> fingerprints;
        if (grade != null && group != null) {
            Integer gradeId = gradeRepository.findIdByGradeUnitAndGroupUnit(grade, group)
                    .orElseThrow(() -> new ResourceNotFoundException("No se encontro el grado y grupo"));
            fingerprints = fingerprintRepository.findAllByGradeGroupId(gradeId).orElse(List.of());
        } else {
            fingerprints = fingerprintRepository.findBySampleIndex(FingerPrintMatcherUtil.CONSOLIDATED_SAMPLE_INDEX);
        }

        return fingerprints.stream()
                .map(this::toSubject)
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public Student findStudent(final Integer studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro el estudiante"));
    }

    @Override
    public Campus findCampus(final Integer campusId) {
        return campusRepository.findById(campusId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro la sede"));
    }

    @Override
    public User findUserByUsername(final String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro el usuario"));
    }

    @Override
    public Optional<AccessLog> findEntry(final Integer studentId, final LocalDate entryDate) {
        return accessLogRepository.findByStudentIdAndEntryDate(studentId, entryDate);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public Optional<AccessLog> findCommittedEntry(final Integer studentId, final LocalDate entryDate) {
        return accessLogRepository.findByStudentIdAndEntryDate(studentId, entryDate);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AccessLog saveLog(final AccessLog accessLog) {
        return accessLogRepository.saveAndFlush(accessLog);
    }

    @Override
    public List<Student> searchActiveStudents(final String query, final int limit) {
        PageRequest pageable = PageRequest.of(0, limit,
                Sort.by("idUser.firstLastName", "idUser.firstName"));
        return studentRepository.searchAdvanced(query, null, null, Boolean.TRUE, pageable).getContent();
    }

    @Override
    public boolean hasBiometric(final User user) {
        return fingerprintRepository.existsByIdUser(user);
    }

    @Override
    public AttendancePageResponse listAttendance(
            final LocalDate date,
            final List<String> grades,
            final List<String> groups,
            final List<AccessStatus> statuses,
            final EntryMethod method,
            final String sortBy,
            final String sortDir,
            final int page,
            final int size
    ) {
        Instant from = date.atStartOfDay(ACCESS_ZONE).toInstant();
        Instant to = date.plusDays(1).atStartOfDay(ACCESS_ZONE).toInstant();
        Sort.Direction direction = "asc".equals(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = "name".equals(sortBy)
                ? Sort.by(direction, "student.idUser.firstLastName", "student.idUser.firstName")
                : Sort.by(direction, "entryTime");
        PageRequest pageable = PageRequest.of(page, size, sort);

        Page<AccessLog> logs = accessLogRepository.search(from, to, grades, groups, statuses, method, pageable);
        List<Object[]> counts = accessLogRepository.countByStatus(from, to, grades, groups, statuses, method);

        long ontime = counts.stream()
                .filter(row -> row[0] == AccessStatus.ON_TIME || row[0] == AccessStatus.EARLY)
                .mapToLong(row -> ((Number) row[1]).longValue())
                .sum();
        long late = counts.stream()
                .filter(row -> row[0] == AccessStatus.LATE)
                .mapToLong(row -> ((Number) row[1]).longValue())
                .sum();

        return new AttendancePageResponse(
                logs.getContent().stream().map(this::toDto).toList(),
                logs.getNumber(),
                logs.getSize(),
                logs.getTotalElements(),
                logs.getTotalPages(),
                ontime,
                late
        );
    }

    @Override
    public List<AttendanceHistoryEntryDto> getHistory(final Integer studentId, final int days, final int limit) {
        Instant from = LocalDate.now(ACCESS_ZONE)
                .minusDays(days - 1L)
                .atStartOfDay(ACCESS_ZONE)
                .toInstant();
        PageRequest pageable = PageRequest.of(0, limit);

        return accessLogRepository.findRecentByStudent(studentId, from, pageable)
                .stream()
                .map(log -> new AttendanceHistoryEntryDto(
                        LocalDate.ofInstant(log.getEntryTime(), ACCESS_ZONE),
                        new AttendanceHistoryEntryDto.EntryDto(
                                log.getEntryTime(),
                                log.getStatus() == AccessStatus.LATE ? "late" : "ontime"
                        )
                ))
                .toList();
    }

    private Optional<FingerPrintMatcherUtil.Subject> toSubject(final Fingerprint fingerprint) {
        return studentRepository.findByIdUser(fingerprint.getIdUser())
                .map(student -> new FingerPrintMatcherUtil.Subject(
                        student.getId(),
                        new FingerprintTemplate(fingerprint.getTemplate())
                ));
    }

    private AttendanceLogDto toDto(final AccessLog log) {
        Student student = log.getStudent();
        User user = student.getIdUser();
        Grade grade = student.getGradeGroup();
        return new AttendanceLogDto(
                String.valueOf(log.getId()),
                String.valueOf(student.getId()),
                new StudentSnapshotDto(
                        fullName(user),
                        initials(user),
                        Integer.parseInt(grade.getGradeUnit()),
                        Integer.parseInt(grade.getGroupUnit())
                ),
                log.getEntryTime(),
                log.getStatus() == AccessStatus.LATE ? "late" : "ontime",
                log.getMethod(),
                log.getManualReason(),
                log.getRecordedBy() == null ? null : log.getRecordedBy().getUsername()
        );
    }

    private String fullName(final User user) {
        return Stream.of(user.getFirstName(), user.getSecondName(), user.getFirstLastName(), user.getSecondLastName())
                .filter(value -> value != null && !value.isBlank())
                .reduce((left, right) -> left + " " + right)
                .orElse("");
    }

    private String initials(final User user) {
        String firstName = firstLetter(user.getFirstName());
        String firstLastName = firstLetter(user.getFirstLastName());
        String initials = (firstName + firstLastName).toUpperCase();
        return initials.isBlank() ? "?" : initials;
    }

    private String firstLetter(final String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.trim().substring(0, 1);
    }
}
