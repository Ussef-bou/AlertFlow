package com.alertflow.dashboardbff.dto;

import lombok.Builder;

@Builder
public record DashboardSummaryDto(
        long totalAlerts,
        long criticalAlerts,
        long majorAlerts,
        long minorAlerts,
        long infoAlerts,
        long activeAlerts,
        long resolvedAlerts,
        long slaBreached,
        long unassignedAlerts
) {
}
