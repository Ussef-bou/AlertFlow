package com.alertflow.decision.model;

import com.omninetworks.alerting.v1.CriticalityLevel;
import com.omninetworks.alerting.v1.Severity;
import com.omninetworks.alerting.v1.Tier;

import java.util.UUID;

public record DecisionMatrixRule(
        UUID id,
        Severity severity,
        CriticalityLevel criticalityLevel,
        boolean correlated,
        Tier tier
) {
}