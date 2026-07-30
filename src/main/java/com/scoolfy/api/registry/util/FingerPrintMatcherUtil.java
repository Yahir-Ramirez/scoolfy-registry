package com.scoolfy.api.registry.util;

import com.machinezoo.sourceafis.FingerprintImage;
import com.machinezoo.sourceafis.FingerprintImageOptions;
import com.machinezoo.sourceafis.FingerprintMatcher;
import com.machinezoo.sourceafis.FingerprintTemplate;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.Optional;

public class FingerPrintMatcherUtil {

    /**
     * Synthetic row marker for the enrolled template used during fast identification.
     */
    public static final int CONSOLIDATED_SAMPLE_INDEX = 99;

    @Value("${scoolfy.registry.biometric-threshold}")
    private double THRESHOLD;

    private FingerPrintMatcherUtil() {
        /*
         * Private Constructor for Utility Class.
         */
    }


    public static byte[] extractTemplate(final byte[] fingerprintImageBytes) {
        return createTemplate(fingerprintImageBytes).toByteArray();
    }

    public static byte[] enrollTemplate(final byte[]... pngSamples) {
        if (pngSamples == null || pngSamples.length == 0) {
            throw new IllegalArgumentException("Se requiere al menos una muestra de huella");
        }

        FingerprintTemplate bestTemplate = null;
        int bestMemory = Integer.MIN_VALUE;

        for (byte[] sample : pngSamples) {
            FingerprintTemplate candidate = createTemplate(sample);
            int memory = candidate.memory();
            if (memory > bestMemory) {
                bestMemory = memory;
                bestTemplate = candidate;
            }
        }

        /*
         * SourceAFIS 3.18 no expone enrolamiento multi-muestra en su API Java;
         * se elige el template con más memoria interna como proxy de riqueza.
         */
        return bestTemplate.toByteArray();
    }

    private static FingerprintTemplate createTemplate(final byte[] fingerprintImageBytes) {
        return new FingerprintTemplate(
                new FingerprintImage(
                        fingerprintImageBytes,
                        new FingerprintImageOptions().dpi(500)
                )
        );
    }

    public record Subject(int studentId, FingerprintTemplate template) {
    }

    public static Optional<Integer> identifyFingerprint(final byte[] capturedTemplateBytes, final List<Subject> candidates,
                                                        final int threshold) {
        FingerprintTemplate probe = new FingerprintTemplate(capturedTemplateBytes);

        FingerprintMatcher matcher = new FingerprintMatcher(probe);

        int bestStudentId = -1;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (Subject candidate : candidates) {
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
