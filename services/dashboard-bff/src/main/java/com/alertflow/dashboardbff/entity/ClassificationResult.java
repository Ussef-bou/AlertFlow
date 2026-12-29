package com.alertflow.dashboardbff.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "classification_results")
@Immutable
@Getter
@Setter
public class ClassificationResult {

    @Id
    private UUID id;

    @Column(name = "alert_id", nullable = false)
    private UUID alertId;

    @Column(nullable = false)
    private String severity;

    @Column(nullable = false)
    private BigDecimal confidence;

    @Column(name = "model_version", nullable = false)
    private String modelVersion;

    @Column(name = "used_fallback", nullable = false)
    private boolean usedFallback;

    /**
     * Stored as JSONB in Postgres. Converted to a raw JSON string via JsonbStringConverter
     * (avoids pulling in an extra hibernate-types dependency for a BFF that only ever
     * reads this column); the service layer parses it with Jackson when building the DTO.
     */
    @Convert(converter = JsonbStringConverter.class)
    @Column(name = "top_features", columnDefinition = "jsonb")
    private String topFeatures;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
