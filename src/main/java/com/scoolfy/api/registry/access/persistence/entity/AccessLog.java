package com.scoolfy.api.registry.access.persistence.entity;

import com.scoolfy.api.registry.access.domain.model.AccessStatus;
import com.scoolfy.api.registry.access.domain.model.EntryMethod;
import com.scoolfy.api.registry.access.domain.model.ManualEntryReason;
import com.scoolfy.api.registry.persistence.entity.Campus;
import com.scoolfy.api.registry.persistence.entity.Student;
import com.scoolfy.api.registry.persistence.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@Entity
@Table(name = "access_log", schema = "control_access", indexes = {
        @Index(name = "idx_access_log_entry_time", columnList = "ENTRY_TIME")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_access_log_student_date", columnNames = {"ID_STUDENT", "ENTRY_DATE"})
})
public class AccessLog {
    @Id
    @Column(name = "ID", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_STUDENT", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_CAMPUS", nullable = false)
    private Campus campus;

    @Column(name = "ENTRY_TIME", nullable = false)
    private Instant entryTime;

    /**
     * Fecha local (America/Bogota) del ingreso. Junto con el estudiante es unica: un ingreso por dia.
     */
    @Column(name = "ENTRY_DATE", nullable = false)
    private LocalDate entryDate;

    @Column(name = "EXPECTED_TIME")
    private LocalTime expectedTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private AccessStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "METHOD", nullable = false, length = 20)
    private EntryMethod method = EntryMethod.BIOMETRIC;

    /**
     * Usuario de porteria que hizo el registro manual. Nulo en ingresos biometricos.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RECORDED_BY")
    private User recordedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "MANUAL_REASON", length = 40)
    private ManualEntryReason manualReason;

    @Column(name = "NOTE", length = 255)
    private String note;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "CREATED_AT", insertable = false, updatable = false)
    private Instant createdAt;
}
