package com.alertflow.classification_service_java.entity;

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

    private String severity;

    @Column(name = "confidence")
    private Double confidence;

    @Column(name = "model_version")
    private String modelVersion;

    @Column(name = "used_fallback")
    private Boolean usedFallback;

    private String status;

    @Column(name = "updated_at")
    private Instant updatedAt;

    public AlertEntity() {}
}

