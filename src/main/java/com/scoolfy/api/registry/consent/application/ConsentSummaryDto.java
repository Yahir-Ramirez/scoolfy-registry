package com.scoolfy.api.registry.consent.application;

import com.scoolfy.api.registry.consent.domain.ConsentStatus;

import java.time.Instant;

public record ConsentSummaryDto(
        ConsentStatus status,
        String guardianName,
        String policyVersion,
        Instant decidedAt,
        Instant revokedAt
) {
    public static ConsentSummaryDto none() {
        return new ConsentSummaryDto(ConsentStatus.NONE, null, null, null, null);
    }
}
