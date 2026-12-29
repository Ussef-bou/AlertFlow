package com.alertflow.notification.idempotency;

public interface NotificationIdempotencyService {

    boolean alreadyProcessed(String notificationId);

    void markAsProcessed(String notificationId);
}