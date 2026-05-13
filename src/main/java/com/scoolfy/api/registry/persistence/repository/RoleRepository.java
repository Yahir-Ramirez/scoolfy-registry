package com.scoolfy.api.registry.persistence.repository;

import com.scoolfy.api.registry.persistence.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Integer> {
}