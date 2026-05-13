package com.scoolfy.api.registry.access.domain.port.out;

import com.scoolfy.api.registry.access.domain.model.AccessStatus;
import com.scoolfy.api.registry.persistence.entity.Campus;
import com.scoolfy.api.registry.persistence.entity.Student;
import com.scoolfy.api.registry.util.FingerPrintMatcherUtil;

import java.time.Instant;
import java.time.LocalTime;
import java.util.List;

public interface AccessCheckInPort {
    List<FingerPrintMatcherUtil.Subject> loadConsolidatedCandidates(String grade, String group);

    Student findStudent(Integer studentId);

    Campus findCampus(Integer campusId);

    void saveLog(Student student, Campus campus, Instant entryTime, LocalTime expectedTime, AccessStatus status);
}
