package com.alertflow.dashboardbff.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.Map;

@Builder
public record ClassificationDetailsDto(
        String severity,
        BigDecimal confidence,
        String modelVersion,
        boolean usedFallback,
        Map<String, Object> topFeatures
) {
}
