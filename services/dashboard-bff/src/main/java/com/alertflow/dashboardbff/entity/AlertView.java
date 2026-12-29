package com.alertflow.dashboardbff.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "alert_views")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertView {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "alert_id", nullable = false)
    private UUID alertId;

    @Column(name = "viewed_by", nullable = false)
    private UUID viewedBy;

    @Column(name = "viewed_at", nullable = false)
    private Instant viewedAt;
}
