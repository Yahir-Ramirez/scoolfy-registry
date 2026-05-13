package com.scoolfy.api.registry.access.application.service;

import com.scoolfy.api.registry.access.application.port.in.AccessCheckInIncoming;
import com.scoolfy.api.registry.access.domain.model.AccessStatus;
import com.scoolfy.api.registry.access.domain.model.request.AccessCheckInRequest;
import com.scoolfy.api.registry.access.domain.model.response.AccessCheckInResponse;
import com.scoolfy.api.registry.access.domain.port.out.AccessCheckInPort;
import com.scoolfy.api.registry.constant.Constant;
import com.scoolfy.api.registry.domain.error.ResourceNotFoundException;
import com.scoolfy.api.registry.persistence.entity.Campus;
import com.scoolfy.api.registry.persistence.entity.Grade;
import com.scoolfy.api.registry.persistence.entity.Student;
import com.scoolfy.api.registry.persistence.entity.User;
import com.scoolfy.api.registry.util.FingerPrintMatcherUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class AccessService implements AccessCheckInIncoming {

    private static final ZoneId ACCESS_ZONE = ZoneId.of("America/Bogota");
    private static final int ON_TIME_TOLERANCE_MINUTES = 15;

    private final AccessCheckInPort accessCheckInPort;

    @Override
    @Transactional
    public AccessCheckInResponse checkIn(final AccessCheckInRequest request) {
        byte[] capturedTemplate = FingerPrintMatcherUtil.extractTemplate(decodeBase64Png(request.fingerprintSample()));
        Integer studentId = FingerPrintMatcherUtil.identifyFingerprint(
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
}
