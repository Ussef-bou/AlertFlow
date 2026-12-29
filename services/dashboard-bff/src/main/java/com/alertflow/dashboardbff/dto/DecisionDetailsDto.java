package com.alertflow.dashboardbff.dto;

import lombok.Builder;

@Builder
public record DecisionDetailsDto(
        String severity,
        String criticalityLevelApplied,
        Boolean correlatedApplied,
        String tier,
        String assignedToName,
        int escalationLevel,
        String status
) {
}
