package com.alertflow.dashboardbff.dto;

import lombok.Builder;

import java.time.Instant;

@Builder
public record SlaDto(
        Integer durationSeconds,
        Instant startedAt,
        long remainingSeconds,
        boolean breached,
        String status
) {
}
