package com.alertflow.dispatch.model;

import com.omninetworks.alerting.v1.ConfidentialityLevel;
import com.omninetworks.alerting.v1.Severity;
import com.omninetworks.alerting.v1.Tier;

public record DispatchContext(
        String alertId,
        String correlationId,
        String department,
        String title,
        String description,
        Severity severity,
        double confidence,
        ConfidentialityLevel confidentialityLevel,
        Tier tier,
        String assignedUserId,
        int escalationLevel
) {

    public DispatchContext {

        if (alertId == null || alertId.isBlank()) {
            throw new IllegalArgumentException(
                    "alertId must not be blank"
            );
        }

        if (assignedUserId == null
                || assignedUserId.isBlank()) {
            throw new IllegalArgumentException(
                    "assignedUserId must not be blank"
            );
        }

        if (severity == null
                || severity == Severity.SEVERITY_UNSPECIFIED) {
            throw new IllegalArgumentException(
                    "severity must be valid"
            );
        }

        if (tier == null
                || tier == Tier.TIER_UNSPECIFIED) {
            throw new IllegalArgumentException(
                    "tier must be valid"
            );
        }

        if (confidentialityLevel == null
                || confidentialityLevel ==
                ConfidentialityLevel.CONFIDENTIALITY_UNSPECIFIED) {

            throw new IllegalArgumentException(
                    "confidentialityLevel must be valid"
            );
        }

        if (escalationLevel < 0) {
            throw new IllegalArgumentException(
                    "escalationLevel must not be negative"
            );
        }
    }
}