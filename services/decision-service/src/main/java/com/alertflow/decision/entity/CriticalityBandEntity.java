package com.alertflow.decision.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "criticality_bands")
public class CriticalityBandEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "label", nullable = false, unique = true)
    private String label;

    @Column(
            name = "min_value",
            nullable = false,
            precision = 3,
            scale = 2
    )
    private BigDecimal minValue;

    @Column(
            name = "max_value",
            nullable = false,
            precision = 3,
            scale = 2
    )
    private BigDecimal maxValue;

    protected CriticalityBandEntity() {
    }

    public UUID getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getMinValue() {
        return minValue;
    }

    public BigDecimal getMaxValue() {
        return maxValue;
    }
}