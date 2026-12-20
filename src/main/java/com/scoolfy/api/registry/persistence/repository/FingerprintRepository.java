package com.scoolfy.api.registry.persistence.repository;

import com.scoolfy.api.registry.persistence.entity.Fingerprint;
import com.scoolfy.api.registry.persistence.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FingerprintRepository extends JpaRepository<Fingerprint, Long> {

    @NativeQuery(value = "select * from fingerprint f where f.SAMPLE_INDEX = 99 and f.ID_USER in (select s.ID_USER from student s where s.GRADE_GROUP = :gradeId)")
    Optional<List<Fingerprint>> findAllByGradeGroupId(@Param("gradeId") Integer gradeId);

    List<Fingerprint> findBySampleIndex(Integer sampleIndex);

    boolean existsByIdUser(User user);

    @Modifying
    @Query("delete from Fingerprint f where f.idUser = :user")
    void deleteByIdUser(@Param("user") User user);

    @Query("SELECT DISTINCT f.finger FROM Fingerprint f WHERE f.idUser.id = :userId")
    List<String> findDistinctFingersByUserId(@Param("userId") Integer userId);
}
