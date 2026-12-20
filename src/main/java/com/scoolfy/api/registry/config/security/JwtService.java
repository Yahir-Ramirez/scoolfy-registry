package com.scoolfy.api.registry.config.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

/**
 * Emite los tokens de acceso. La validacion la hace el resource server de Spring
 * con el {@code JwtDecoder} definido en {@link WebSecurityConfig}.
 */
@Service
public class JwtService {

    public static final String ROLE_CLAIM = "role";
    public static final String CAMPUS_CLAIM = "campusId";
    public static final String USER_ID_CLAIM = "uid";

    private final JwtEncoder encoder;
    private final SecurityProperties properties;
    private final Clock clock;

    @Autowired
    public JwtService(final JwtEncoder encoder, final SecurityProperties properties) {
        this(encoder, properties, Clock.systemUTC());
    }

    JwtService(final JwtEncoder encoder, final SecurityProperties properties, final Clock clock) {
        this.encoder = encoder;
        this.properties = properties;
        this.clock = clock;
    }

    public IssuedToken issue(final Integer userId, final String username, final String role, final Integer campusId) {
        Instant now = clock.instant();
        Instant expiresAt = now.plus(properties.jwt().expiration());

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(properties.jwt().issuer())
                .subject(username)
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim(USER_ID_CLAIM, userId)
                .claim(ROLE_CLAIM, role);
        if (campusId != null) {
            claims.claim(CAMPUS_CLAIM, campusId);
        }

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
        return new IssuedToken(token, expiresAt);
    }

    public record IssuedToken(String token, Instant expiresAt) {
    }
}
