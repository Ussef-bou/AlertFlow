package com.alertflow.notification.service;

import com.alertflow.notification.exception.ChannelDisabledException;
import com.alertflow.notification.exception.NotificationProcessingException;
import com.alertflow.notification.idempotency.NotificationIdempotencyService;
import com.alertflow.notification.model.NotificationContext;
import com.omninetworks.alerting.v1.NotificationCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(NotificationOrchestrator.class);

    private final NotificationChannelRouter channelRouter;
    private final NotificationIdempotencyService idempotencyService;
    private final NotificationPersistenceService persistenceService;

    public NotificationOrchestrator(
            NotificationChannelRouter channelRouter,
            NotificationIdempotencyService idempotencyService,
            NotificationPersistenceService persistenceService
    ) {
        this.channelRouter = channelRouter;
        this.idempotencyService = idempotencyService;
        this.persistenceService = persistenceService;
    }

    @Transactional
    public void process(NotificationCommand command) {

        if (command == null) {
            throw new NotificationProcessingException("NotificationCommand must not be null");
        }

        String notificationId = command.getNotificationId();

        if (notificationId == null || notificationId.isBlank()) {
            throw new NotificationProcessingException("Notification ID must not be blank");
        }

        // ✅ 1. Vérification d'idempotence
        if (idempotencyService.alreadyProcessed(notificationId)) {
            log.info("Notification already processed: {}", notificationId);
            return;
        }

        NotificationContext context = toContext(command);

        // ✅ 2. Vérifier si le canal est activé AVANT toute persistence
        if (!channelRouter.isChannelEnabled(context.channel())) {
            log.warn(
                    "Channel {} is disabled, skipping notification {} for alert {}",
                    context.channel(),
                    notificationId,
                    context.alertId()
            );


            persistenceService.recordSkipped(command, "Channel " + context.channel() + " is disabled");


            idempotencyService.markAsProcessed(notificationId);

            log.info("Notification skipped successfully: {}", notificationId);
            return;
        }


        boolean success = false;
        try {
            channelRouter.route(context);
            success = true;
        } catch (ChannelDisabledException e) {

            log.warn("Channel disabled during routing: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {

            persistenceService.recordAttempt(command, false, e.getMessage());
            log.error("Notification processing failed: {}", notificationId, e);
            throw new NotificationProcessingException(
                    "Failed to send notification: " + notificationId,
                    e,
                    true
            );
        }


        persistenceService.recordAttempt(command, true, null);
        idempotencyService.markAsProcessed(notificationId);
        log.info("Notification processed successfully: {}", notificationId);
    }

    private NotificationContext toContext(NotificationCommand command) {
        return new NotificationContext(
                command.getNotificationId(),
                command.getAlertId(),
                command.getCorrelationId(),
                command.getRecipientUserId(),
                command.getChannel(),
                command.getSubject(),
                command.getMessage(),
                command.getSeverity(),
                command.getConfidentialityLevel(),
                command.getEscalationLevel()
        );
    }
}