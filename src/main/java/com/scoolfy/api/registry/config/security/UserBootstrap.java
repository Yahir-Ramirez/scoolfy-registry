package com.scoolfy.api.registry.config.security;

import com.scoolfy.api.registry.persistence.entity.Campus;
import com.scoolfy.api.registry.persistence.entity.Role;
import com.scoolfy.api.registry.persistence.entity.User;
import com.scoolfy.api.registry.persistence.entity.UserCampus;
import com.scoolfy.api.registry.persistence.entity.UserRole;
import com.scoolfy.api.registry.persistence.entity.UserRoleId;
import com.scoolfy.api.registry.persistence.repository.CampusRepository;
import com.scoolfy.api.registry.persistence.repository.RoleRepository;
import com.scoolfy.api.registry.persistence.repository.UserCampusRepository;
import com.scoolfy.api.registry.persistence.repository.UserRepository;
import com.scoolfy.api.registry.persistence.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Crea los usuarios iniciales {@code admin} (ADMIN) y {@code gate} (GATE) si no existen y
 * se configuro su contrasena. No modifica usuarios existentes.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserBootstrap implements ApplicationRunner {

    private final SecurityProperties properties;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserCampusRepository userCampusRepository;
    private final CampusRepository campusRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${scoolfy.registry.default-campus-id}")
    private Integer defaultCampusId;

    @Override
    @Transactional
    public void run(final ApplicationArguments args) {
        create("admin", "Administrador", properties.bootstrap().adminPassword(), WebSecurityConfig.ROLE_ADMIN);
        create("gate", "Porteria", properties.bootstrap().gatePassword(), WebSecurityConfig.ROLE_GATE);
    }

    private void create(final String username, final String firstName, final String password, final String roleName) {
        if (password == null || password.isBlank() || userRepository.findByUsername(username).isPresent()) {
            return;
        }
        Role role = roleRepository.findByName(roleName).orElse(null);
        if (role == null) {
            log.warn("No existe el rol {}; no se crea el usuario {}", roleName, username);
            return;
        }

        User user = new User();
        user.setFirstName(firstName);
        user.setFirstLastName("Scoolfy");
        user.setEmail(username + "@scoolfy.local");
        user.setIdentification("SYS-" + username.toUpperCase());
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setActive(Boolean.TRUE);
        user.setCreatedAt(Instant.now());
        user = userRepository.save(user);

        UserRoleId id = new UserRoleId();
        id.setIdUser(user.getId());
        id.setIdRole(role.getId());
        UserRole userRole = new UserRole();
        userRole.setId(id);
        userRole.setIdUser(user);
        userRole.setIdRole(role);
        userRoleRepository.save(userRole);

        Campus campus = campusRepository.findById(defaultCampusId).orElse(null);
        if (campus != null) {
            UserCampus userCampus = new UserCampus();
            userCampus.setIdUser(user);
            userCampus.setIdCampus(campus);
            userCampus.setTotalAccess(Boolean.FALSE);
            userCampus.setAssignedAt(Instant.now());
            userCampusRepository.save(userCampus);
        }

        log.warn("Usuario inicial '{}' creado con rol {}. Cambie su contrasena antes de usar el sistema en produccion.",
                username, roleName);
    }
}
