package com.alertflow.dashboardbff.dto;

import lombok.Builder;

@Builder
public record ServiceStatusDto(
        String serviceName,
        String status,
        Long responseTimeMs,
        String errorMessage
) {
}
