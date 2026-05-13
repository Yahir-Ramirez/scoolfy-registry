package com.scoolfy.api.registry.access.persistence.repository;

import com.scoolfy.api.registry.access.persistence.entity.AccessLog;
import com.scoolfy.api.registry.persistence.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AccessLogRepository extends JpaRepository<AccessLog, Long> {
    @Modifying
    @Query("delete from AccessLog a where a.student = :student")
    void deleteByStudent(@Param("student") Student student);
}
