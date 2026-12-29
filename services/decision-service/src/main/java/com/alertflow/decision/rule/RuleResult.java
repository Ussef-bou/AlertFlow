    package com.alertflow.decision.rule;

    import com.omninetworks.alerting.v1.CriticalityLevel;
    import com.omninetworks.alerting.v1.Tier;

    public record RuleResult(
            Tier tier,
            CriticalityLevel criticalityLevel,
            boolean correlatedApplied
    ) {
    }