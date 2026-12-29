package com.alertflow.enrichment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "sources")
@Getter
@Setter
public class Source {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 30)
    private String type;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "reliability_score",
            nullable = false,
            precision = 3,
            scale = 2)
    private BigDecimal reliabilityScore;

    @Column(nullable = false)
    private boolean active;
}