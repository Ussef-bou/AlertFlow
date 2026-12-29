package com.alertflow.dashboardbff.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

/**
 * Row shape for GET /api/dashboard/alerts (table view).
 */
@Builder
public record AlertDto(
        UUID id,
        String title,
        String departmentName,
        String severity,
        String tier,
        String status,
        String assignedToName,
        boolean unassigned,
        Instant receivedAt,
        Integer slaDurationSeconds,
        Instant slaStartedAt,
        Boolean slaBreached
) {
}
