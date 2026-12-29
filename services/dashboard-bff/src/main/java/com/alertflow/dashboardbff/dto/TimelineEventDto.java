package com.alertflow.dashboardbff.dto;

import lombok.Builder;

import java.time.Instant;

/**
 * A single step in an alert's reconstructed E2E timeline (Option A: built at read time
 * from alerts / classification_results / alert_assignments / notifications, with no
 * dedicated alert_events writes required from the pipeline services).
 */
@Builder
public record TimelineEventDto(
        String eventType,
        String label,
        Instant occurredAt,
        String detail
) {
}
