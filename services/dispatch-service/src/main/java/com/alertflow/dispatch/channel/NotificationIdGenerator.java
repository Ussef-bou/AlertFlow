package com.alertflow.dispatch.channel;

import com.alertflow.dispatch.model.DispatchContext;
import com.alertflow.dispatch.model.DispatchPlan;
import com.omninetworks.alerting.v1.NotificationChannelType;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class NotificationIdGenerator {

    private NotificationIdGenerator() {
    }

    public static String generate(
            DispatchContext context,
            DispatchPlan plan,
            NotificationChannelType channel
    ) {

        String idempotencyKey =
                context.alertId()
                        + ":"
                        + plan.recipientUserId()
                        + ":"
                        + channel.name()
                        + ":"
                        + context.escalationLevel();

        return UUID.nameUUIDFromBytes(
                idempotencyKey.getBytes(StandardCharsets.UTF_8)
        ).toString();
    }
}