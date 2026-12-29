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
@Table(name = "alert_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "alert_id", nullable = false)
    private UUID alertId;

    @Column(name = "assigned_user_id")
    private UUID assignedUserId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_user_id", insertable = false, updatable = false)
    private AppUser assignedUser;

    @Column(name = "assigned_automation_id")
    private UUID assignedAutomationId;

    @Column(name = "escalation_level", nullable = false)
    private int escalationLevel;

    @Column(nullable = false)
    private String outcome;

    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;

    @Column(name = "outcome_at")
    private Instant outcomeAt;
}
