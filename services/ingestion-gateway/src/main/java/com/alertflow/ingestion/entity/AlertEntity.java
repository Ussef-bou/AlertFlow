package com.alertflow.ingestion.entity;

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

    @Column(name = "correlation_id", nullable = false)
    private UUID correlationId;

    @Column(name = "source_id", nullable = false)
    private UUID sourceId;

    @Column(name = "source_type_snapshot", nullable = false)
    private String sourceTypeSnapshot;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "confidentiality_level", nullable = false)
    private String confidentialityLevel;

    @Column(nullable = false)
    private String title;

    private String description;

    @Column(nullable = false)
    private String status;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}