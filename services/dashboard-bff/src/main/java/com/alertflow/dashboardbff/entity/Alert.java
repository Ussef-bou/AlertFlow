package com.alertflow.dashboardbff.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;


@Entity
@Table(name = "alerts")
@Getter
@Setter
public class Alert {

    @Id
    private UUID id;

    @Column(name = "correlation_id", nullable = false)
    private UUID correlationId;

    @Column(name = "source_id", nullable = false)
    private UUID sourceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_id", insertable = false, updatable = false)
    private Source source;

    @Column(name = "source_type_snapshot", nullable = false)
    private String sourceTypeSnapshot;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", insertable = false, updatable = false)
    private Department department;

    @Column(name = "confidentiality_level", nullable = false)
    private String confidentialityLevel;

    @Column(nullable = false)
    private String title;

    @Column
    private String description;

    @Column(name = "required_skill_id")
    private UUID requiredSkillId;

    // ---- Enrichment features ----
    @Column(name = "business_criticality")
    private BigDecimal businessCriticality;

    @Column(name = "source_reliability_snapshot")
    private BigDecimal sourceReliabilitySnapshot;

    @Column(name = "historical_frequency_24h", nullable = false)
    private int historicalFrequency24h;

    @Column(name = "correlation_count", nullable = false)
    private int correlationCount;

    @Column(name = "is_duplicate", nullable = false)
    private boolean duplicate;

    @Column(name = "duplicate_count", nullable = false)
    private int duplicateCount;

    @Column(name = "metrics_severity")
    private String metricsSeverity;

    @Column(name = "keyword_score")
    private BigDecimal keywordScore;

    @Column(name = "resource_name")
    private String resourceName;

    // ---- Classification ----
    @Column
    private String severity;

    @Column
    private String tier;

    @Column
    private BigDecimal confidence;

    @Column(name = "model_version")
    private String modelVersion;

    @Column(name = "used_fallback", nullable = false)
    private boolean usedFallback;

    // ---- Decision snapshot ----
    @Column(name = "criticality_level_applied")
    private String criticalityLevelApplied;

    @Column(name = "correlated_applied")
    private Boolean correlatedApplied;

    @Column(name = "decision_matrix_id")
    private UUID decisionMatrixId;

    // ---- Lifecycle ----
    @Column(nullable = false)
    private String status;

    // ---- Assignment ----
    @Column(name = "assigned_user_id")
    private UUID assignedUserId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_user_id", insertable = false, updatable = false)
    private AppUser assignedUser;

    @Column(name = "assigned_automation_id")
    private UUID assignedAutomationId;

    @Column(name = "escalation_level", nullable = false)
    private int escalationLevel;

    // ---- Resolution ----
    @Column(name = "resolution_note")
    private String resolutionNote;

    @Column(name = "resolved_by")
    private UUID resolvedBy;

    // ---- Timestamps ----
    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @Column(name = "notified_at")
    private Instant notifiedAt;

    @Column(name = "acknowledged_at")
    private Instant acknowledgedAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "sla_duration_seconds")
    private Integer slaDurationSeconds;
}
