package com.scoolfy.api.registry.domain.port.out;

import com.scoolfy.api.registry.persistence.entity.Fingerprint;
import com.scoolfy.api.registry.persistence.entity.User;

import java.util.List;

public interface FingerprintPort {
    void save(User user, String finger, byte[] template, byte[] templateImage);

    List<Fingerprint> loadCandidates(String gradeId, String groupId);
}
