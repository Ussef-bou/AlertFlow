package com.alertflow.notification.channel;

import com.alertflow.notification.model.NotificationContext;
import com.omninetworks.alerting.v1.NotificationChannelType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class WebSocketNotificationSender
        implements NotificationSender {

    private static final Logger log =
            LoggerFactory.getLogger(
                    WebSocketNotificationSender.class
            );

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketNotificationSender(
            SimpMessagingTemplate messagingTemplate
    ) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public NotificationChannelType getChannelType() {
        return NotificationChannelType.WEBSOCKET;
    }

    @Override
    public void send(
            NotificationContext context
    ) {

        String destination =
                "/topic/users/"
                        + context.recipientUserId();

        messagingTemplate.convertAndSend(
                destination,
                context
        );

        log.info(
                "WebSocket notification sent: " +
                        "notificationId={}, recipientUserId={}",
                context.notificationId(),
                context.recipientUserId()
        );
    }
}