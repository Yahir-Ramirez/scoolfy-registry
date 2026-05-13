package com.scoolfy.api.registry.persistence.adapter;

import com.machinezoo.sourceafis.FingerprintTemplate;
import com.scoolfy.api.registry.domain.port.out.FingerprintPort;
import com.scoolfy.api.registry.persistence.entity.Fingerprint;
import com.scoolfy.api.registry.persistence.entity.User;
import com.scoolfy.api.registry.persistence.repository.FingerprintRepository;
import com.scoolfy.api.registry.persistence.repository.GradeRepository;
import com.scoolfy.api.registry.util.FingerPrintMatcherUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FingerprintAdapter implements FingerprintPort {

    private final FingerprintRepository fingerprintRepository;
    private final GradeRepository gradeRepository;

    @Override
    public void saveSample(final User user, final String finger, final int sampleIndex, final byte[] template, final byte[] templateImage) {
        Fingerprint fingerprint = new Fingerprint();
        fingerprint.setIdUser(user);
        fingerprint.setFinger(finger);
        fingerprint.setSampleIndex(sampleIndex);
        fingerprint.setTemplate(template);
        fingerprint.setTemplateImage(templateImage);
        fingerprintRepository.save(fingerprint);
    }

    @Override
    public void saveConsolidated(final User user, final String finger, final byte[] enrolledTemplate) {
        saveSample(user, finger, FingerPrintMatcherUtil.CONSOLIDATED_SAMPLE_INDEX, enrolledTemplate, null);
    }

    @Override
    public void deleteByUser(final User user) {
        fingerprintRepository.deleteByIdUser(user);
    }

    @Override
    public List<Fingerprint> loadCandidates(final String gradeId, final String groupId) {
        Integer idGrade = gradeRepository.findIdByGradeUnitAndGroupUnit(gradeId, groupId).orElseThrow();
        return fingerprintRepository.findAllByGradeGroupId(idGrade).orElseThrow();
    }

    /**
     * Loads FingerPrint candidates by grade.
     * <p>
     *
     * @param gradeId grade identifier
     * @param groupId group identifier
     * @return @{@link List<FingerPrintMatcherUtil.Subject>} List of Fingerprint/User (id) pairs
     *
     */
    public List<FingerPrintMatcherUtil.Subject> loadFPCandidatesByGrade(final String gradeId, final String groupId) {
        return loadCandidates(gradeId, groupId)
                .stream()
                .map(fp -> new FingerPrintMatcherUtil.Subject(
                        fp.getIdUser().getId(),
                        new FingerprintTemplate(fp.getTemplate())
                ))
                .toList();
    }
}
