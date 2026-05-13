package com.scoolfy.api.registry.access.persistence.entity;

import com.scoolfy.api.registry.access.domain.model.AccessStatus;
import com.scoolfy.api.registry.persistence.entity.Campus;
import com.scoolfy.api.registry.persistence.entity.Student;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.time.LocalTime;

@Getter
@Setter
@Entity
@Table(name = "access_log", schema = "control_access", indexes = {
        @Index(name = "idx_access_log_entry_time", columnList = "ENTRY_TIME")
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

    @Column(name = "EXPECTED_TIME")
    private LocalTime expectedTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private AccessStatus status;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "CREATED_AT", insertable = false, updatable = false)
    private Instant createdAt;
}
