package com.scoolfy.api.registry.util;

import com.machinezoo.sourceafis.FingerprintMatcher;
import com.machinezoo.sourceafis.FingerprintTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Servicio de identificacion biometrica con umbral configurable.
 */
@Component
public class FingerprintMatchService {

    private final double threshold;

    public FingerprintMatchService(
            @Value("${scoolfy.registry.biometric-threshold:40.0}") final double threshold) {
        this.threshold = threshold;
    }

    public double getThreshold() {
        return threshold;
    }

    public Optional<Integer> identify(final byte[] capturedTemplateBytes,
                                      final List<FingerPrintMatcherUtil.Subject> candidates) {
        FingerprintTemplate probe = new FingerprintTemplate(capturedTemplateBytes);
        FingerprintMatcher matcher = new FingerprintMatcher(probe);

        int bestStudentId = -1;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (FingerPrintMatcherUtil.Subject candidate : candidates) {
            double score = matcher.match(candidate.template());
            if (score > bestScore) {
                bestScore = score;
                bestStudentId = candidate.studentId();
            }
        }

        return bestScore >= threshold
                ? Optional.of(bestStudentId)
                : Optional.empty();
    }
}
