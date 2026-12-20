package com.scoolfy.api.registry.persistence.adapter;

import com.scoolfy.api.registry.access.persistence.repository.AccessLogRepository;
import com.scoolfy.api.registry.application.dto.PageResponse;
import com.scoolfy.api.registry.application.dto.RegisteredStudentDto;
import com.scoolfy.api.registry.application.dto.StudentDetailDto;
import com.scoolfy.api.registry.application.dto.StudentSummaryDto;
import com.scoolfy.api.registry.constant.Constant;
import com.scoolfy.api.registry.domain.error.DomainException;
import com.scoolfy.api.registry.domain.error.ResourceNotFoundException;
import com.scoolfy.api.registry.domain.model.request.FingerprintCapture;
import com.scoolfy.api.registry.domain.model.request.RegistryStudentUpdateRequest;
import com.scoolfy.api.registry.domain.port.out.DeleteStudentPort;
import com.scoolfy.api.registry.domain.port.out.FingerprintPort;
import com.scoolfy.api.registry.domain.port.out.GetAllStudentsPort;
import com.scoolfy.api.registry.domain.port.out.GetStudentByIdPort;
import com.scoolfy.api.registry.domain.port.out.UpdateStudentPort;
import com.scoolfy.api.registry.persistence.entity.Grade;
import com.scoolfy.api.registry.persistence.entity.Student;
import com.scoolfy.api.registry.persistence.entity.User;
import com.scoolfy.api.registry.persistence.error.StudentAlreadyExistsException;
import com.scoolfy.api.registry.persistence.repository.FingerprintRepository;
import com.scoolfy.api.registry.persistence.repository.GradeRepository;
import com.scoolfy.api.registry.persistence.repository.StudentRepository;
import com.scoolfy.api.registry.persistence.repository.UserRepository;
import com.scoolfy.api.registry.util.FingerPrintMatcherUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.List;
import java.util.Objects;

@Repository
@RequiredArgsConstructor
public class StudentAdapter implements GetAllStudentsPort, GetStudentByIdPort, UpdateStudentPort, DeleteStudentPort {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final GradeRepository gradeRepository;
    private final FingerprintRepository fingerprintRepository;
    private final FingerprintPort fingerprintPort;
    private final AccessLogRepository accessLogRepository;

    @Override
    public PageResponse<StudentSummaryDto> getAll(
            final int page,
            final int size,
            final String search,
            final List<String> grades,
            final List<String> groups,
            final Boolean active,
            final String sortBy,
            final String sortDir
    ) {
        Sort.Direction direction = "desc".equals(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sort = "nuip".equals(sortBy)
                ? Sort.by(direction, "idUser.identification")
                : Sort.by(direction, "idUser.firstLastName", "idUser.firstName");
        PageRequest pageable = PageRequest.of(page, size, sort);
        return PageResponse.of(studentRepository.searchAdvanced(search, grades, groups, active, pageable).map(this::toSummary));
    }

    @Override
    public StudentDetailDto getById(final Integer id) {
        Student student = findStudent(id);
        List<String> fingers = fingerprintRepository.findDistinctFingersByUserId(student.getIdUser().getId());
        return toDetail(student, fingers);
    }

    @Override
    @Transactional
    public RegisteredStudentDto update(final Integer id, final RegistryStudentUpdateRequest request) {
        Student student = findStudent(id);
        User user = student.getIdUser();

        user.setFirstName(request.firstName());
        user.setSecondName(request.secondName());
        user.setFirstLastName(request.firstLastName());
        user.setSecondLastName(request.secondLastName());
        user.setIdentification(request.idStudent());
        user.setEmail(request.email());
        user.setPhone(request.phone());

        Grade grade = gradeRepository.findByGradeUnitAndGroupUnit(request.grade(), request.group())
                .orElseGet(() -> {
                    Grade g = new Grade();
                    g.setGradeUnit(request.grade());
                    g.setGroupUnit(request.group());
                    g.setDefaultEntryTime(Constant.DEFAULT_ENTRY_TIME);
                    return gradeRepository.save(g);
                });
        student.setGradeGroup(grade);

        try {
            user = userRepository.saveAndFlush(user);
            student = studentRepository.saveAndFlush(student);
        } catch (DataIntegrityViolationException ex) {
            throw new StudentAlreadyExistsException(duplicateUserMessage(ex));
        }

        if (request.fingerprints() != null && !request.fingerprints().isEmpty()) {
            if (request.fingerprints().size() != 3) {
                throw new DomainException("Debe enviar exactamente 3 huellas para reemplazarlas");
            }
            fingerprintPort.deleteByUser(user);
            saveFingerprints(user, request.fingerprints());
        }

        return new RegisteredStudentDto(student.getId(), user.getId(), user.getUsername());
    }

    @Override
    @Transactional
    public void delete(final Integer id) {
        Student student = findStudent(id);
        User user = student.getIdUser();
        accessLogRepository.deleteByStudent(student);
        fingerprintPort.deleteByUser(user);
        studentRepository.delete(student);
        userRepository.delete(user);
    }

    private Student findStudent(final Integer id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro el estudiante"));
    }

    private StudentSummaryDto toSummary(final Student student) {
        User user = student.getIdUser();
        Grade grade = student.getGradeGroup();
        return new StudentSummaryDto(
                student.getId(),
                user.getFirstName(),
                user.getSecondName(),
                user.getFirstLastName(),
                user.getSecondLastName(),
                user.getIdentification(),
                user.getEmail(),
                user.getPhone(),
                grade.getGradeUnit(),
                grade.getGroupUnit(),
                user.getActive()
        );
    }

    private StudentDetailDto toDetail(final Student student, final List<String> fingers) {
        User user = student.getIdUser();
        Grade grade = student.getGradeGroup();
        return new StudentDetailDto(
                student.getId(),
                user.getFirstName(),
                user.getSecondName(),
                user.getFirstLastName(),
                user.getSecondLastName(),
                user.getIdentification(),
                user.getEmail(),
                user.getPhone(),
                grade.getGradeUnit(),
                grade.getGroupUnit(),
                user.getActive(),
                fingers,
                user.getCreatedAt(),
                null
        );
    }

    private void saveFingerprints(final User user, final List<FingerprintCapture> fingerprints) {
        for (FingerprintCapture capture : fingerprints) {
            List<byte[]> samples = capture.getSamples()
                    .stream()
                    .filter(Objects::nonNull)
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
        return "El estudiante ya existe por un campo unico";
    }
}
