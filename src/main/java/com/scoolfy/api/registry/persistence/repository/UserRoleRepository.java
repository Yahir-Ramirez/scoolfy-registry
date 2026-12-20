package com.scoolfy.api.registry.persistence.repository;

import com.scoolfy.api.registry.persistence.entity.UserRole;
import com.scoolfy.api.registry.persistence.entity.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {

    @Query("SELECT ur.idRole.name FROM UserRole ur WHERE ur.idUser.id = :userId")
    List<String> findRoleNamesByUserId(@Param("userId") Integer userId);
}
