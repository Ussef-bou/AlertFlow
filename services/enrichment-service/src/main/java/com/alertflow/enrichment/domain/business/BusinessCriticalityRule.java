package com.alertflow.enrichment.domain.business;

import java.util.UUID;

public record BusinessCriticalityRule(
        UUID id,
        UUID departmentId,
        double criticalityScore,
        boolean active
) {
}