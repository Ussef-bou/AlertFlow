package com.alertflow.notification.model;

import com.omninetworks.alerting.v1.ConfidentialityLevel;
import com.omninetworks.alerting.v1.NotificationChannelType;
import com.omninetworks.alerting.v1.Severity;

public record NotificationContext(
        String notificationId,
        String alertId,
        String correlationId,
        String recipientUserId,
        NotificationChannelType channel,
        String subject,
        String message,
        Severity severity,
        ConfidentialityLevel confidentialityLevel,
        int escalationLevel
) {

    public NotificationContext {

        if (notificationId == null || notificationId.isBlank()) {
            throw new IllegalArgumentException(
                    "notificationId must not be blank"
            );
        }

        if (alertId == null || alertId.isBlank()) {
            throw new IllegalArgumentException(
                    "alertId must not be blank"
            );
        }

        if (recipientUserId == null || recipientUserId.isBlank()) {
            throw new IllegalArgumentException(
                    "recipientUserId must not be blank"
            );
        }

        if (channel == null
                || channel ==
                NotificationChannelType.NOTIFICATION_CHANNEL_UNSPECIFIED) {

            throw new IllegalArgumentException(
                    "Notification channel must be valid"
            );
        }

        if (severity == null
                || severity.name().equals("SEVERITY_UNSPECIFIED")) {

            throw new IllegalArgumentException(
                    "Severity must be valid"
            );
        }

        if (confidentialityLevel == null
                || confidentialityLevel ==
                ConfidentialityLevel.CONFIDENTIALITY_UNSPECIFIED) {

            throw new IllegalArgumentException(
                    "Confidentiality level must be valid"
            );
        }

        if (escalationLevel < 0) {
            throw new IllegalArgumentException(
                    "Escalation level must not be negative"
            );
        }
    }
}