package com.alertflow.decision.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "alert_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertAssignmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "alert_id", nullable = false)
    private UUID alertId;

    @Column(name = "assigned_user_id")
    private UUID assignedUserId;

    @Column(name = "escalation_level", nullable = false)
    private Integer escalationLevel;

    @Column(nullable = false)
    private String outcome;

    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;
}