-- Autorizacion del tratamiento de datos biometricos (Ley 1581 de 2012, art. 5-7).
-- Cada decision (autoriza, no autoriza) es una fila; la vigente es la mas reciente.
-- La revocacion marca REVOKED_AT y REVOKED_BY sobre la fila vigente.

CREATE TABLE biometric_consent (
    ID                    BIGINT       NOT NULL AUTO_INCREMENT,
    ID_STUDENT            INT          NOT NULL,
    DECISION              VARCHAR(20)  NOT NULL,
    GUARDIAN_NAME         VARCHAR(200) NOT NULL,
    GUARDIAN_ID_TYPE      VARCHAR(10)  NOT NULL,
    GUARDIAN_ID_NUMBER    VARCHAR(30)  NOT NULL,
    GUARDIAN_RELATIONSHIP VARCHAR(20)  NOT NULL,
    POLICY_VERSION        VARCHAR(20)  NOT NULL,
    CHANNEL               VARCHAR(20)  NOT NULL,
    EVIDENCE_REF          VARCHAR(100) NULL,
    DECIDED_AT            DATETIME(6)  NOT NULL,
    RECORDED_BY           INT          NULL,
    REVOKED_AT            DATETIME(6)  NULL,
    REVOKED_BY            INT          NULL,
    PRIMARY KEY (ID),
    KEY idx_biometric_consent_student (ID_STUDENT),
    CONSTRAINT biometric_consent_student_fk FOREIGN KEY (ID_STUDENT) REFERENCES student (ID) ON DELETE CASCADE,
    CONSTRAINT biometric_consent_recorded_by_fk FOREIGN KEY (RECORDED_BY) REFERENCES `user` (ID),
    CONSTRAINT biometric_consent_revoked_by_fk FOREIGN KEY (REVOKED_BY) REFERENCES `user` (ID)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
