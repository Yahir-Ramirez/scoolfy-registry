package com.scoolfy.api.registry.consent.persistence;

import com.scoolfy.api.registry.consent.domain.ConsentChannel;
import com.scoolfy.api.registry.consent.domain.ConsentDecision;
import com.scoolfy.api.registry.consent.domain.GuardianRelationship;
import com.scoolfy.api.registry.persistence.entity.Student;
import com.scoolfy.api.registry.persistence.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "biometric_consent", schema = "control_access", indexes = {
        @Index(name = "idx_biometric_consent_student", columnList = "ID_STUDENT")
})
public class BiometricConsent {
    @Id
    @Column(name = "ID", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "ID_STUDENT", nullable = false)
    private Student student;

    @Enumerated(EnumType.STRING)
    @Column(name = "DECISION", nullable = false, length = 20)
    private ConsentDecision decision;

    @Column(name = "GUARDIAN_NAME", nullable = false, length = 200)
    private String guardianName;

    @Column(name = "GUARDIAN_ID_TYPE", nullable = false, length = 10)
    private String guardianIdType;

    @Column(name = "GUARDIAN_ID_NUMBER", nullable = false, length = 30)
    private String guardianIdNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "GUARDIAN_RELATIONSHIP", nullable = false, length = 20)
    private GuardianRelationship guardianRelationship;

    @Column(name = "POLICY_VERSION", nullable = false, length = 20)
    private String policyVersion;

    @Enumerated(EnumType.STRING)
    @Column(name = "CHANNEL", nullable = false, length = 20)
    private ConsentChannel channel;

    @Column(name = "EVIDENCE_REF", length = 100)
    private String evidenceRef;

    @Column(name = "DECIDED_AT", nullable = false)
    private Instant decidedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RECORDED_BY")
    private User recordedBy;

    @Column(name = "REVOKED_AT")
    private Instant revokedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "REVOKED_BY")
    private User revokedBy;
}
