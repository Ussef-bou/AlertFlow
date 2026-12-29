package com.alertflow.decision.model;

import java.math.BigDecimal;
import java.util.UUID;

public record BusinessCriticalityRule(
        UUID id,
        UUID departmentId,
        BigDecimal criticalityScore,
        boolean active
) { }