package com.scoolfy.api.registry.domain.port.out;

import com.scoolfy.api.registry.persistence.entity.Fingerprint;
import com.scoolfy.api.registry.persistence.entity.User;

import java.util.List;

public interface FingerprintPort {
    void saveSample(User user, String finger, int sampleIndex, byte[] template, byte[] templateImage);

    void saveConsolidated(User user, String finger, byte[] enrolledTemplate);

    void deleteByUser(User user);

    List<Fingerprint> loadCandidates(String gradeId, String groupId);
}
