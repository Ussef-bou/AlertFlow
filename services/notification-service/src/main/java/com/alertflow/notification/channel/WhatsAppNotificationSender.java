package com.alertflow.notification.channel;

import com.alertflow.notification.model.NotificationContext;
import com.omninetworks.alerting.v1.NotificationChannelType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class WhatsAppNotificationSender
        implements NotificationSender {

    private static final Logger log =
            LoggerFactory.getLogger(
                    WhatsAppNotificationSender.class
            );

    @Override
    public NotificationChannelType getChannelType() {

        return NotificationChannelType.WHATSAPP;
    }

    @Override
    public void send(
            NotificationContext context
    ) {

        log.info(
                "WhatsApp notification requested: " +
                        "notificationId={}, recipientUserId={}",
                context.notificationId(),
                context.recipientUserId()
        );

        throw new UnsupportedOperationException(
                "WhatsApp provider is not configured"
        );
    }
}