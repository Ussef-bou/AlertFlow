package com.alertflow.decision.model;

import com.omninetworks.alerting.v1.Severity;

public record DecisionContext(
        String alertId,
        String correlationId,

        String department,

        Severity severity,
        double classificationConfidence,

        double businessCriticality,
        double sourceReliabilityScore,

        int historicalFrequency24h,
        int correlationCount,

        boolean duplicate,
        int duplicateCount,

        String metricsSeverity,
        double keywordScore
) {
}