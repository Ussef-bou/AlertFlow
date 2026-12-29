package com.alertflow.decision.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(
        name = "decision_matrix",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_decision_matrix_combination",
                        columnNames = {
                                "severity",
                                "criticality_level",
                                "correlated"
                        }
                )
        }
)
public class DecisionMatrixRuleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "severity", nullable = false, length = 20)
    private String severity;

    @Column(
            name = "criticality_level",
            nullable = false,
            length = 10
    )
    private String criticalityLevel;

    @Column(name = "correlated", nullable = false)
    private boolean correlated;

    @Column(name = "tier", nullable = false, length = 30)
    private String tier;

    protected DecisionMatrixRuleEntity() {
    }

    public UUID getId() {
        return id;
    }

    public String getSeverity() {
        return severity;
    }

    public String getCriticalityLevel() {
        return criticalityLevel;
    }

    public boolean isCorrelated() {
        return correlated;
    }

    public String getTier() {
        return tier;
    }
}