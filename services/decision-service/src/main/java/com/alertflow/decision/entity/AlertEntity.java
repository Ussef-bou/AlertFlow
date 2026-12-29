package com.alertflow.decision.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "alerts")
@Getter
@Setter
public class AlertEntity {

    @Id
    private UUID id;

    @Column(name = "correlation_id")
    private UUID correlationId;

    @Column(name = "department_id")
    private UUID departmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", insertable = false, updatable = false)
    private DepartmentEntity department;

    @Column(name = "title")
    private String title;

    @Column(name = "severity")
    private String severity;

    private String tier;

    @Column(name = "criticality_level_applied")
    private String criticalityLevelApplied;

    @Column(name = "correlated_applied")
    private Boolean correlatedApplied;

    private String status;

    @Column(name = "assigned_user_id")
    private UUID assignedUserId;

    @Column(name = "escalation_level")
    private Integer escalationLevel;

    @Column(name = "received_at")
    private Instant receivedAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "sla_duration_seconds")
    private Integer slaDurationSeconds;

    public AlertEntity() {}
}