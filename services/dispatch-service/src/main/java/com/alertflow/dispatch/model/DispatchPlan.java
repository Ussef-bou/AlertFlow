package com.alertflow.dispatch.model;

import com.omninetworks.alerting.v1.NotificationChannelType;

import java.util.List;

public record DispatchPlan(
        String recipientUserId,
        List<NotificationChannelType> channels
) {

    public DispatchPlan {
        if (recipientUserId == null || recipientUserId.isBlank()) {
            throw new IllegalArgumentException(
                    "recipientUserId must not be blank"
            );
        }

        if (channels == null) {
            throw new IllegalArgumentException(
                    "channels must not be null"
            );
        }

        channels = List.copyOf(channels);
    }

    public boolean hasChannels() {
        return !channels.isEmpty();
    }
}