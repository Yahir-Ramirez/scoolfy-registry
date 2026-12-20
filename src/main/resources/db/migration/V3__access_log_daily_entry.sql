-- Un ingreso por estudiante y dia (#12) y registro manual de porteria.

ALTER TABLE access_log
    ADD COLUMN ENTRY_DATE    DATE         NULL AFTER ENTRY_TIME,
    ADD COLUMN METHOD        VARCHAR(20)  NOT NULL DEFAULT 'BIOMETRIC' AFTER STATUS,
    ADD COLUMN RECORDED_BY   INT          NULL AFTER METHOD,
    ADD COLUMN MANUAL_REASON VARCHAR(40)  NULL AFTER RECORDED_BY,
    ADD COLUMN NOTE          VARCHAR(255) NULL AFTER MANUAL_REASON;

-- Hibernate guarda ENTRY_TIME (Instant) en UTC. Colombia no tiene horario de verano,
-- asi que la fecha local de Bogota es la de ENTRY_TIME menos 5 horas.
UPDATE access_log SET ENTRY_DATE = DATE(ENTRY_TIME - INTERVAL 5 HOUR) WHERE ENTRY_DATE IS NULL;

-- Conservar solo el primer ingreso de cada estudiante por dia.
DELETE a
FROM access_log a
JOIN access_log b
  ON a.ID_STUDENT = b.ID_STUDENT
 AND a.ENTRY_DATE = b.ENTRY_DATE
 AND (b.ENTRY_TIME < a.ENTRY_TIME OR (b.ENTRY_TIME = a.ENTRY_TIME AND b.ID < a.ID));

ALTER TABLE access_log
    MODIFY COLUMN ENTRY_DATE DATE NOT NULL,
    ADD CONSTRAINT uk_access_log_student_date UNIQUE (ID_STUDENT, ENTRY_DATE),
    ADD KEY idx_access_log_method (METHOD),
    ADD CONSTRAINT access_log_recorded_by_fk FOREIGN KEY (RECORDED_BY) REFERENCES `user` (ID);
