package com.alertflow.dashboardbff.dto;

import lombok.Builder;

@Builder
public record DepartmentStatsDto(
        String departmentName,
        long alertCount
) {
}
