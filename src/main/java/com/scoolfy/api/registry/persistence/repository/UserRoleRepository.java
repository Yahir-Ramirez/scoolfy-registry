package com.scoolfy.api.registry.persistence.repository;

import com.scoolfy.api.registry.persistence.entity.UserRole;
import com.scoolfy.api.registry.persistence.entity.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
}