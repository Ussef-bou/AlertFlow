package com.alertflow.classification_service_java.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "classification_results")
@Getter
@Setter
public class ClassificationResultEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "alert_id", nullable = false)
    private UUID alertId;

    @Column(nullable = false)
    private String severity;

    @Column(nullable = false)
    private Double confidence;

    @Column(name = "model_version", nullable = false)
    private String modelVersion;

    @Column(name = "used_fallback", nullable = false)
    private boolean usedFallback;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "top_features")
    private String topFeaturesJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}