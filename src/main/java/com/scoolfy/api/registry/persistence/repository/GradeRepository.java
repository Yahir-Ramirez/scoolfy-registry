package com.scoolfy.api.registry.persistence.repository;

import com.scoolfy.api.registry.persistence.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface GradeRepository extends JpaRepository<Grade, Integer> {
    Optional<Grade> findByGradeUnitAndGroupUnit(String gradeUnit, String groupUnit);

    @Query("SELECT g.id FROM Grade g WHERE g.gradeUnit = :gradeUnit AND g.groupUnit = :groupUnit")
    Optional<Integer> findIdByGradeUnitAndGroupUnit(@Param("gradeUnit") String gradeUnit,
                                                   @Param("groupUnit") String groupUnit);
}