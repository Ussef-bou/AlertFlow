package com.alertflow.dispatch.channel;

import com.alertflow.dispatch.model.DispatchContext;
import com.alertflow.dispatch.model.DispatchPlan;
import com.google.protobuf.Timestamp;
import com.omninetworks.alerting.v1.NotificationChannelType;
import com.omninetworks.alerting.v1.NotificationCommand;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class NotificationCommandBuilder {

    public NotificationCommand build(
            DispatchContext context,
            DispatchPlan plan,
            NotificationChannelType channel,
            String subject,
            String message
    ) {

        Instant now = Instant.now();

        return NotificationCommand.newBuilder()
                .setNotificationId(
                        NotificationIdGenerator.generate(
                                context,
                                plan,
                                channel
                        )
                )
                .setAlertId(context.alertId())
                .setCorrelationId(context.correlationId())
                .setRecipientUserId(
                        plan.recipientUserId()
                )
                .setChannel(channel)
                .setSubject(subject)
                .setMessage(message)
                .setSeverity(context.severity())
                .setConfidentialityLevel(
                        context.confidentialityLevel()
                )
                .setCreatedAt(
                        Timestamp.newBuilder()
                                .setSeconds(now.getEpochSecond())
                                .setNanos(now.getNano())
                                .build()
                )
                .setEscalationLevel(
                        context.escalationLevel()
                )
                .build();
    }
}