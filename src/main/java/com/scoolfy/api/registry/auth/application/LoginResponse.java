package com.scoolfy.api.registry.auth.application;

import java.time.Instant;

public record LoginResponse(
        String token,
        String tokenType,
        String role,
        Integer campusId,
        String username,
        String fullName,
        Instant expiresAt
) {
}
