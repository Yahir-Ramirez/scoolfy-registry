package com.scoolfy.api.registry.persistence.repository;

import com.scoolfy.api.registry.persistence.entity.UserCampus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserCampusRepository extends JpaRepository<UserCampus, Long> {

    @Query("SELECT uc.idCampus.id FROM UserCampus uc WHERE uc.idUser.id = :userId ORDER BY uc.id")
    List<Integer> findCampusIdsByUserId(@Param("userId") Integer userId);
}
