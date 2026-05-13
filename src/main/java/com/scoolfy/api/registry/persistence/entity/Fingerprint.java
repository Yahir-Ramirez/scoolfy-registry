package com.scoolfy.api.registry.persistence.entity;

import com.scoolfy.api.registry.persistence.converter.ByteArrayBase64Converter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "fingerprint", schema = "control_access", indexes = {
        @Index(name = "ID_USER", columnList = "ID_USER")
})
public class Fingerprint {
    @Id
    @Column(name = "ID", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_USER", nullable = false)
    private User idUser;

    @Column(name = "FINGER", length = 30, nullable = false)
    private String finger;

    @ColumnDefault("0")
    @Column(name = "SAMPLE_INDEX", nullable = false)
    private Integer sampleIndex;

    @Lob
    @Convert(converter = ByteArrayBase64Converter.class)
    @Column(name = "TEMPLATE", nullable = false, columnDefinition = "MEDIUMTEXT")
    private byte[] template;

    @Lob
    @Column(name = "TEMPLATE_IMAGE", nullable = true, columnDefinition = "MEDIUMBLOB")
    private byte[] templateImage;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "REGISTRY_DATE")
    private Instant registryDate;

}
