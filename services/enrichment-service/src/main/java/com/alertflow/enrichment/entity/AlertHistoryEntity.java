package com.alertflow.enrichment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "alerts")
@Getter
@Setter
public class AlertHistoryEntity {

    @Id
    private UUID id;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "source_id")
    private UUID sourceId;

    @Column(name = "correlation_id")
    private UUID correlationId;

    private String title;
    private String description;

    @Column(name = "received_at")
    private Instant receivedAt;

    @Column(name = "business_criticality")
    private Double businessCriticality;

    @Column(name = "source_reliability_snapshot")
    private Double sourceReliabilitySnapshot;

    @Column(name = "historical_frequency_24h")
    private Integer historicalFrequency24h;

    @Column(name = "correlation_count")
    private Integer correlationCount;

    @Column(name = "is_duplicate")
    private Boolean isDuplicate;

    @Column(name = "duplicate_count")
    private Integer duplicateCount;

    @Column(name = "metrics_severity")
    private String metricsSeverity;

    @Column(name = "keyword_score")
    private Double keywordScore;

    private String status;

    @Column(name = "updated_at")
    private Instant updatedAt;

    // ✅ CONSTRUCTEUR PAR DÉFAUT PROTECTED (nom corrigé)
    protected AlertHistoryEntity() {}

    // ✅ CONSTRUCTEUR AVEC PARAMÈTRES (optionnel)
    public AlertHistoryEntity(
            UUID id,
            UUID departmentId,
            UUID sourceId,
            UUID correlationId,
            String title,
            String description,
            Instant receivedAt,
            Double businessCriticality,
            Double sourceReliabilitySnapshot,
            Integer historicalFrequency24h,
            Integer correlationCount,
            Boolean isDuplicate,
            Integer duplicateCount,
            String metricsSeverity,
            Double keywordScore,
            String status,
            Instant updatedAt
    ) {
        this.id = id;
        this.departmentId = departmentId;
        this.sourceId = sourceId;
        this.correlationId = correlationId;
        this.title = title;
        this.description = description;
        this.receivedAt = receivedAt;
        this.businessCriticality = businessCriticality;
        this.sourceReliabilitySnapshot = sourceReliabilitySnapshot;
        this.historicalFrequency24h = historicalFrequency24h;
        this.correlationCount = correlationCount;
        this.isDuplicate = isDuplicate;
        this.duplicateCount = duplicateCount;
        this.metricsSeverity = metricsSeverity;
        this.keywordScore = keywordScore;
        this.status = status;
        this.updatedAt = updatedAt;
    }
}