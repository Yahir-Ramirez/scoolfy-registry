package com.scoolfy.api.registry.access.domain.port.out;

import com.scoolfy.api.registry.access.persistence.entity.AccessLog;
import com.scoolfy.api.registry.persistence.entity.Campus;
import com.scoolfy.api.registry.persistence.entity.Student;
import com.scoolfy.api.registry.persistence.entity.User;
import com.scoolfy.api.registry.util.FingerPrintMatcherUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AccessCheckInPort {
    List<FingerPrintMatcherUtil.Subject> loadConsolidatedCandidates(String grade, String group);

    Student findStudent(Integer studentId);

    Campus findCampus(Integer campusId);

    User findUserByUsername(String username);

    Optional<AccessLog> findEntry(Integer studentId, LocalDate entryDate);

    /**
     * Igual que {@link #findEntry} pero en una transaccion nueva, para ver ingresos confirmados por
     * otra peticion despues de que empezo la transaccion actual (MySQL usa REPEATABLE READ).
     */
    Optional<AccessLog> findCommittedEntry(Integer studentId, LocalDate entryDate);

    /**
     * Guarda el ingreso en su propia transaccion. Lanza
     * {@link org.springframework.dao.DataIntegrityViolationException} si ya existe uno ese dia.
     */
    AccessLog saveLog(AccessLog accessLog);

    List<Student> searchActiveStudents(String query, int limit);

    boolean hasBiometric(User user);
}
