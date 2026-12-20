package com.scoolfy.api.registry.config.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

/**
 * Configuracion de seguridad leida de {@code scoolfy.security.*}.
 */
@ConfigurationProperties(prefix = "scoolfy.security")
public record SecurityProperties(Jwt jwt, Cors cors, Bootstrap bootstrap) {

    private static final int MIN_SECRET_BYTES = 32;

    public SecurityProperties {
        if (jwt == null || jwt.secret() == null
                || jwt.secret().getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    "scoolfy.security.jwt.secret (JWT_SECRET) debe tener al menos " + MIN_SECRET_BYTES + " bytes");
        }
        if (cors == null) {
            cors = new Cors(List.of());
        }
        if (bootstrap == null) {
            bootstrap = new Bootstrap(null, null);
        }
    }

    public record Jwt(String secret, Duration expiration, String issuer) {
        public Jwt {
            expiration = expiration == null ? Duration.ofHours(8) : expiration;
            issuer = issuer == null || issuer.isBlank() ? "scoolfy" : issuer;
        }
    }

    public record Cors(List<String> allowedOrigins) {
        public Cors {
            allowedOrigins = allowedOrigins == null ? List.of() : allowedOrigins;
        }
    }

    /**
     * Contrasenas para crear los usuarios iniciales admin y gate si no existen.
     * Vacias = no se crean.
     */
    public record Bootstrap(String adminPassword, String gatePassword) {
    }
}
