package com.scoolfy.api.registry.auth.application;

import com.scoolfy.api.registry.config.security.JwtService;
import com.scoolfy.api.registry.config.security.WebSecurityConfig;
import com.scoolfy.api.registry.persistence.entity.User;
import com.scoolfy.api.registry.persistence.repository.UserCampusRepository;
import com.scoolfy.api.registry.persistence.repository.UserRepository;
import com.scoolfy.api.registry.persistence.repository.UserRoleRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserCampusRepository userCampusRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final Integer defaultCampusId;
    /**
     * Hash de referencia para igualar el tiempo de respuesta cuando el usuario no existe.
     */
    private final String dummyHash;

    public AuthService(final UserRepository userRepository,
                       final UserRoleRepository userRoleRepository,
                       final UserCampusRepository userCampusRepository,
                       final PasswordEncoder passwordEncoder,
                       final JwtService jwtService,
                       @Value("${scoolfy.registry.default-campus-id}") final Integer defaultCampusId) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.userCampusRepository = userCampusRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.defaultCampusId = defaultCampusId;
        this.dummyHash = passwordEncoder.encode("scoolfy-dummy-password");
    }

    @Transactional(readOnly = true)
    public LoginResponse login(final LoginRequest request) {
        Optional<User> found = userRepository.findByUsername(request.username().trim());
        String hash = found.map(User::getPasswordHash).filter(h -> h != null && !h.isBlank()).orElse(dummyHash);
        boolean passwordOk = passwordEncoder.matches(request.password(), hash);

        User user = found.filter(u -> passwordOk)
                .filter(u -> u.getPasswordHash() != null && !u.getPasswordHash().isBlank())
                .filter(u -> !Boolean.FALSE.equals(u.getActive()))
                .orElseThrow(InvalidCredentialsException::new);

        String role = resolveRole(userRoleRepository.findRoleNamesByUserId(user.getId()))
                .orElseThrow(InvalidCredentialsException::new);
        Integer campusId = userCampusRepository.findCampusIdsByUserId(user.getId())
                .stream()
                .findFirst()
                .orElse(defaultCampusId);

        JwtService.IssuedToken token = jwtService.issue(user.getId(), user.getUsername(), role, campusId);
        return new LoginResponse(
                token.token(),
                "Bearer",
                role,
                campusId,
                user.getUsername(),
                fullName(user),
                token.expiresAt()
        );
    }

    /**
     * Un usuario con ambos roles entra como ADMIN.
     */
    private Optional<String> resolveRole(final List<String> roles) {
        if (roles.contains(WebSecurityConfig.ROLE_ADMIN)) {
            return Optional.of(WebSecurityConfig.ROLE_ADMIN);
        }
        if (roles.contains(WebSecurityConfig.ROLE_GATE)) {
            return Optional.of(WebSecurityConfig.ROLE_GATE);
        }
        return Optional.empty();
    }

    private String fullName(final User user) {
        return Stream.of(user.getFirstName(), user.getSecondName(), user.getFirstLastName(), user.getSecondLastName())
                .filter(value -> value != null && !value.isBlank())
                .collect(Collectors.joining(" "));
    }
}
