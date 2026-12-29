package com.alertflow.decision.entity;

import jakarta.persistence.*;
import lombok.*;
import com.omninetworks.alerting.v1.Severity;
import com.omninetworks.alerting.v1.Tier;

import java.util.UUID;

@Entity
@Table(
        name = "sla_timers",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_sla_timer_tier_severity",
                        columnNames = {"tier", "severity"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SlaTimer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Tier tier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Severity severity;

    @Column(name = "duration_seconds", nullable = false)
    private Integer durationSeconds;
}