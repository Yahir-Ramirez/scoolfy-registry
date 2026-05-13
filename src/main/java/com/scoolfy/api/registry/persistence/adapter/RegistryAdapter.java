package com.scoolfy.api.registry.persistence.adapter;

import com.scoolfy.api.registry.access.persistence.repository.AccessLogRepository;
import com.scoolfy.api.registry.application.command.RegisterStudentCommand;
import com.scoolfy.api.registry.application.dto.RegistrySummaryDto;
import com.scoolfy.api.registry.application.dto.RegisteredStudentDto;
import com.scoolfy.api.registry.constant.Constant;
import com.scoolfy.api.registry.domain.model.request.FingerprintCapture;
import com.scoolfy.api.registry.domain.port.out.FingerprintPort;
import com.scoolfy.api.registry.domain.port.out.GetRegistrySummaryPort;
import com.scoolfy.api.registry.domain.port.out.RegisterStudentPort;
import com.scoolfy.api.registry.infrastructure.mapper.StudentMapper;
import com.scoolfy.api.registry.infrastructure.mapper.UserMapper;
import com.scoolfy.api.registry.persistence.entity.Campus;
import com.scoolfy.api.registry.persistence.entity.Grade;
import com.scoolfy.api.registry.persistence.entity.Student;
import com.scoolfy.api.registry.persistence.entity.User;
import com.scoolfy.api.registry.persistence.entity.UserCampus;
import com.scoolfy.api.registry.persistence.repository.CampusRepository;
import com.scoolfy.api.registry.persistence.repository.GradeRepository;
import com.scoolfy.api.registry.persistence.repository.StudentRepository;
import com.scoolfy.api.registry.persistence.repository.UserCampusRepository;
import com.scoolfy.api.registry.persistence.repository.UserRepository;
import com.scoolfy.api.registry.persistence.error.StudentAlreadyExistsException;
import com.scoolfy.api.registry.util.FingerPrintMatcherUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Base64;
import java.util.List;


@Repository
@RequiredArgsConstructor
public class RegistryAdapter implements RegisterStudentPort, GetRegistrySummaryPort {

    private final static Logger LOGGER = LoggerFactory.getLogger(RegistryAdapter.class);
    private static final ZoneId REGISTRY_ZONE = ZoneId.of("America/Bogota");

    private final UserRepository userRepository;
    private final CampusRepository campusRepository;
    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final AccessLogRepository accessLogRepository;
    private final UserCampusRepository userCampusRepository;
    private final FingerprintPort fingerprintPort;
    private final UserMapper userMapper;
    private final StudentMapper studentMapper;

    @Value("${scoolfy.registry.default-campus-id}")
    private Integer defaultCampusId;

    @Override
    @Transactional
    public RegisteredStudentDto registerStudent(RegisterStudentCommand cmd) {

        // Crear Usuario
        User user = userMapper.toEntity(cmd);
        try {
            user = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw new StudentAlreadyExistsException(duplicateUserMessage(ex));
        }

        String username = createUserName(cmd.firstName(), cmd.firstLastName(), user.getId().toString());
        int isUpdated = userRepository.updateUserName(username, user.getId());

        if (isUpdated == 0) {
            throw new RuntimeException("Error al actualizar el nombre de usuario");
        }

        linkUserToDefaultCampus(user);

        // Buscar o crear grade
        Grade grade = gradeRepository.findByGradeUnitAndGroupUnit(cmd.grade(), cmd.group())
                    .orElseGet(() -> {
                    Grade g = new Grade();
                    g.setGradeUnit(cmd.grade());
                    g.setGroupUnit(cmd.group());
                    g.setDefaultEntryTime(Constant.DEFAULT_ENTRY_TIME);
                    return gradeRepository.save(g);
                });

        // Crear Student
        Student student = studentMapper.toEntity(cmd, user, grade);
        student = studentRepository.save(student);

        saveFingerprints(user, cmd.fingerprints());

        LOGGER.info("Estudiante {} creado exitósamente", student.getId());

        return new RegisteredStudentDto(
                student.getId(),
                user.getId(),
                username
        );
    }

    @Override
    public RegistrySummaryDto getSummary() {
        long totalStudents = studentRepository.count();
        LocalDate today = LocalDate.now(REGISTRY_ZONE);
        Instant from = today.atStartOfDay(REGISTRY_ZONE).toInstant();
        Instant to = today.plusDays(1).atStartOfDay(REGISTRY_ZONE).toInstant();
        long todayAttendanceCount = accessLogRepository.countByEntryTimeBetween(from, to);
        return new RegistrySummaryDto(totalStudents, todayAttendanceCount);
    }

    private String createUserName(final String firstName, final String firstLastName, final String idUser) {
        return String.format("%s.%s%s", firstName.replaceAll("\\s+", "").toLowerCase(),
                firstLastName.replaceAll("\\s+", "").toLowerCase(), idUser);
    }

    private void linkUserToDefaultCampus(final User user) {
        Campus campus = campusRepository.findById(defaultCampusId)
                .orElseThrow(() -> new IllegalStateException(
                        "Sede por defecto (id=" + defaultCampusId + ") no existe. "
                                + "Configura scoolfy.registry.default-campus-id o crea la sede."));

        UserCampus link = new UserCampus();
        link.setIdUser(user);
        link.setIdCampus(campus);
        userCampusRepository.save(link);
    }

    private void saveFingerprints(final User user, final List<FingerprintCapture> fingerprints) {
        for (FingerprintCapture capture : fingerprints) {
            List<byte[]> samples = capture.getSamples()
                    .stream()
                    .map(this::decodeBase64Png)
                    .toList();

            for (int i = 0; i < samples.size(); i++) {
                byte[] sample = samples.get(i);
                fingerprintPort.saveSample(
                        user,
                        capture.getFinger(),
                        i,
                        FingerPrintMatcherUtil.extractTemplate(sample),
                        sample
                );
            }

            fingerprintPort.saveConsolidated(
                    user,
                    capture.getFinger(),
                    FingerPrintMatcherUtil.enrollTemplate(samples.toArray(byte[][]::new))
            );
        }
    }

    private byte[] decodeBase64Png(final String value) {
        String content = value.contains(",") ? value.substring(value.indexOf(',') + 1) : value;
        return Base64.getDecoder().decode(content);
    }

    private String duplicateUserMessage(final DataIntegrityViolationException ex) {
        String message = ex.getMostSpecificCause().getMessage();
        if (message != null && message.contains("EMAIL")) {
            return "El email ingresado ya existe";
        }
        if (message != null && message.contains("IDENTIFICATION")) {
            return "El NUIP ingresado ya existe";
        }
        return "El estudiante ya existe por un campo único";
    }
}
