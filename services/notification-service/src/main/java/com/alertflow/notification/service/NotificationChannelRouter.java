package com.alertflow.notification.service;

import com.alertflow.notification.channel.NotificationSender;
import com.alertflow.notification.config.NotificationProperties;
import com.alertflow.notification.exception.ChannelDisabledException;
import com.alertflow.notification.exception.NotificationProcessingException;
import com.alertflow.notification.model.NotificationContext;
import com.omninetworks.alerting.v1.NotificationChannelType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificationChannelRouter {

    private static final Logger log = LoggerFactory.getLogger(NotificationChannelRouter.class);

    private final Map<NotificationChannelType, NotificationSender> senders;
    private final Map<NotificationChannelType, Boolean> channelEnabledStatus;

    public NotificationChannelRouter(
            List<NotificationSender> notificationSenders,
            NotificationProperties properties
    ) {

        this.senders = new EnumMap<>(NotificationChannelType.class);
        this.channelEnabledStatus = new EnumMap<>(NotificationChannelType.class);

        for (NotificationSender sender : notificationSenders) {
            NotificationChannelType channel = sender.getChannelType();

            if (senders.containsKey(channel)) {
                throw new IllegalStateException(
                        "Duplicate notification sender for channel: " + channel
                );
            }

            senders.put(channel, sender);


            boolean enabled = isChannelEnabled(channel, properties);
            channelEnabledStatus.put(channel, enabled);

            log.info("Channel {} is {}", channel, enabled ? "ENABLED" : "DISABLED");
        }
    }

    public boolean isChannelEnabled(NotificationChannelType channel) {
        return channelEnabledStatus.getOrDefault(channel, false);
    }


    private boolean isChannelEnabled(NotificationChannelType channel, NotificationProperties properties) {
        if (channel == NotificationChannelType.EMAIL) {
            return properties.getEmail() != null && properties.getEmail().isEnabled();
        } else if (channel == NotificationChannelType.WEBSOCKET) {
            return true;

        } else {
            return false;
        }
    }

    public void route(NotificationContext context) {

        if (context == null) {
            throw new NotificationProcessingException("NotificationContext must not be null");
        }

        NotificationChannelType channel = context.channel();

        if (channel == NotificationChannelType.NOTIFICATION_CHANNEL_UNSPECIFIED) {
            throw new NotificationProcessingException("Notification channel is unspecified");
        }


        if (!isChannelEnabled(channel)) {
            throw new ChannelDisabledException("Channel " + channel + " is disabled");
        }

        NotificationSender sender = senders.get(channel);

        if (sender == null) {
            throw new NotificationProcessingException(
                    "No notification sender registered for channel: " + channel
            );
        }

        sender.send(context);
    }
}