package com.scoolfy.api.registry.access.persistence.repository;

import com.scoolfy.api.registry.access.domain.model.AccessStatus;
import com.scoolfy.api.registry.access.domain.model.EntryMethod;
import com.scoolfy.api.registry.access.persistence.entity.AccessLog;
import com.scoolfy.api.registry.persistence.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.List;

public interface AccessLogRepository extends JpaRepository<AccessLog, Long> {
    Optional<AccessLog> findByStudentIdAndEntryDate(Integer studentId, LocalDate entryDate);

    @Modifying
    @Query("delete from AccessLog a where a.student = :student")
    void deleteByStudent(@Param("student") Student student);

    @Query("""
            SELECT al FROM AccessLog al
            JOIN al.student s
            JOIN s.gradeGroup g
            WHERE al.entryTime >= :from AND al.entryTime < :to
              AND (:grades IS NULL OR g.gradeUnit IN :grades)
              AND (:groups IS NULL OR g.groupUnit IN :groups)
              AND (:statuses IS NULL OR al.status IN :statuses)
              AND (:method IS NULL OR al.method = :method)
            """)
    Page<AccessLog> search(
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("grades") List<String> grades,
            @Param("groups") List<String> groups,
            @Param("statuses") List<AccessStatus> statuses,
            @Param("method") EntryMethod method,
            Pageable pageable
    );

    @Query("""
            SELECT al.status, COUNT(al) FROM AccessLog al
            JOIN al.student s
            JOIN s.gradeGroup g
            WHERE al.entryTime >= :from AND al.entryTime < :to
              AND (:grades IS NULL OR g.gradeUnit IN :grades)
              AND (:groups IS NULL OR g.groupUnit IN :groups)
              AND (:statuses IS NULL OR al.status IN :statuses)
              AND (:method IS NULL OR al.method = :method)
            GROUP BY al.status
            """)
    List<Object[]> countByStatus(
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("grades") List<String> grades,
            @Param("groups") List<String> groups,
            @Param("statuses") List<AccessStatus> statuses,
            @Param("method") EntryMethod method
    );

    @Query("""
            SELECT COUNT(al) FROM AccessLog al
            WHERE al.entryTime >= :from AND al.entryTime < :to
            """)
    long countByEntryTimeBetween(@Param("from") Instant from, @Param("to") Instant to);

    @Query("""
            SELECT al FROM AccessLog al
            WHERE al.student.id = :studentId
              AND al.entryTime >= :from
            ORDER BY al.entryTime DESC
            """)
    List<AccessLog> findRecentByStudent(
            @Param("studentId") Integer studentId,
            @Param("from") Instant from,
            Pageable pageable
    );
}
