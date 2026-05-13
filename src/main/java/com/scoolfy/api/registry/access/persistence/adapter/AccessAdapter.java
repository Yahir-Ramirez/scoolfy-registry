package com.scoolfy.api.registry.access.persistence.adapter;

import com.machinezoo.sourceafis.FingerprintTemplate;
import com.scoolfy.api.registry.access.domain.model.AccessStatus;
import com.scoolfy.api.registry.access.domain.port.out.AccessCheckInPort;
import com.scoolfy.api.registry.access.persistence.entity.AccessLog;
import com.scoolfy.api.registry.access.persistence.repository.AccessLogRepository;
import com.scoolfy.api.registry.domain.error.ResourceNotFoundException;
import com.scoolfy.api.registry.persistence.entity.Campus;
import com.scoolfy.api.registry.persistence.entity.Fingerprint;
import com.scoolfy.api.registry.persistence.entity.Student;
import com.scoolfy.api.registry.persistence.repository.CampusRepository;
import com.scoolfy.api.registry.persistence.repository.FingerprintRepository;
import com.scoolfy.api.registry.persistence.repository.GradeRepository;
import com.scoolfy.api.registry.persistence.repository.StudentRepository;
import com.scoolfy.api.registry.util.FingerPrintMatcherUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class AccessAdapter implements AccessCheckInPort {

    private final FingerprintRepository fingerprintRepository;
    private final StudentRepository studentRepository;
    private final GradeRepository gradeRepository;
    private final CampusRepository campusRepository;
    private final AccessLogRepository accessLogRepository;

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
    public void saveLog(
            final Student student,
            final Campus campus,
            final Instant entryTime,
            final LocalTime expectedTime,
            final AccessStatus status
    ) {
        AccessLog accessLog = new AccessLog();
        accessLog.setStudent(student);
        accessLog.setCampus(campus);
        accessLog.setEntryTime(entryTime);
        accessLog.setExpectedTime(expectedTime);
        accessLog.setStatus(status);
        accessLogRepository.save(accessLog);
    }

    private Optional<FingerPrintMatcherUtil.Subject> toSubject(final Fingerprint fingerprint) {
        return studentRepository.findByIdUser(fingerprint.getIdUser())
                .map(student -> new FingerPrintMatcherUtil.Subject(
                        student.getId(),
                        new FingerprintTemplate(fingerprint.getTemplate())
                ));
    }
}
