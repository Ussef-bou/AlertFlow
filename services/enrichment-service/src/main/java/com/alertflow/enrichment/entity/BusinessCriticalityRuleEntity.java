package com.alertflow.enrichment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "business_criticality_rules")
@Getter
@Setter
public class BusinessCriticalityRuleEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "criticality_score", nullable = false,
            precision = 3, scale = 2)
    private BigDecimal criticalityScore;

    @Column(nullable = false)
    private boolean active;
}