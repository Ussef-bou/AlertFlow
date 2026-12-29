package com.alertflow.notification.channel;

import com.alertflow.notification.model.NotificationContext;
import com.omninetworks.alerting.v1.NotificationChannelType;

public interface NotificationSender {

    NotificationChannelType getChannelType();

    void send(NotificationContext context);
}