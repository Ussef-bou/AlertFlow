package com.alertflow.dashboardbff.dto;

import lombok.Builder;

import java.time.Instant;

@Builder
public record AssignmentDto(
        String assignedToName,
        int escalationLevel,
        String outcome,
        Instant assignedAt,
        Instant outcomeAt
) {
}
