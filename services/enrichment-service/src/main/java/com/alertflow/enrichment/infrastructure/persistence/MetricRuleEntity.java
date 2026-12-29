package com.alertflow.enrichment.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "metric_rules")
@Getter
@Setter
public class MetricRuleEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "metric", nullable = false, length = 100)
    private String metric;

    @Column(name = "operator", nullable = false, length = 2)
    private String operator;

    @Column(name = "threshold", nullable = false, precision = 10, scale = 2)
    private BigDecimal threshold;

    @Column(name = "severity", nullable = false, length = 20)
    private String severity;

    @Column(name = "weight", nullable = false, precision = 3, scale = 2)
    private BigDecimal weight;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}