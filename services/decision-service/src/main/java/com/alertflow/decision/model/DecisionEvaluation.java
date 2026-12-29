package com.alertflow.decision.model;

import com.omninetworks.alerting.v1.CriticalityLevel;
import com.omninetworks.alerting.v1.Tier;

public record DecisionEvaluation(
        Tier tier,
        CriticalityLevel criticalityLevelApplied,
        boolean correlatedApplied,
        int escalationLevel
) {
}