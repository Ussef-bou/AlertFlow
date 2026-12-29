package com.alertflow.decision.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "business_criticality_rules")
public class BusinessCriticalityRuleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "criticality_score", nullable = false, precision = 3, scale = 2)
    private BigDecimal criticalityScore;

    @Column(name = "active", nullable = false)
    private boolean active;

    protected BusinessCriticalityRuleEntity() {}

    public UUID getId() { return id; }
    public UUID getDepartmentId() { return departmentId; }
    public BigDecimal getCriticalityScore() { return criticalityScore; }
    public boolean isActive() { return active; }
}