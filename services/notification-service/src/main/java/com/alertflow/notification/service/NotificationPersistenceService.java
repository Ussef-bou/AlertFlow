package com.alertflow.notification.service;

import com.alertflow.notification.entity.AlertEntity;
import com.alertflow.notification.entity.NotificationEntity;
import com.alertflow.notification.repository.AlertRepository;
import com.alertflow.notification.repository.NotificationRepository;
import com.omninetworks.alerting.v1.NotificationCommand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationPersistenceService {

    private final NotificationRepository notificationRepository;
    private final AlertRepository alertRepository;

    @Transactional
    public void recordAttempt(NotificationCommand command, boolean success, String errorMessage) {
        try {
            NotificationEntity entity = NotificationEntity.builder()
                    .notificationId(command.getNotificationId())
                    .alertId(UUID.fromString(command.getAlertId()))
                    .recipientId(command.getRecipientUserId().isBlank() ? null : UUID.fromString(command.getRecipientUserId()))
                    .channel(command.getChannel().name())
                    .subject(command.getSubject())
                    .message(command.getMessage())
                    .status(success ? "SENT" : "FAILED")
                    .failureReason(success ? null : errorMessage)
                    .sentAt(success ? Instant.now() : null)
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .retryCount(0)
                    .maxRetries(3)
                    .build();

            notificationRepository.save(entity);
            log.debug("Recorded attempt for notification {}: success={}", command.getNotificationId(), success);

            if (success) {
                updateAlertStatus(command.getAlertId(), "NOTIFIED");
            }
        } catch (Exception e) {

            if (e.getMessage() != null && e.getMessage().contains("duplicate key")) {
                log.warn("Notification {} already exists in database, skipping persistence",
                        command.getNotificationId());
            } else {
                log.error("Failed to record attempt for notification {}", command.getNotificationId(), e);
                throw e;
            }
        }
    }


    @Transactional
    public void recordSkipped(NotificationCommand command, String reason) {
        try {
            // Vérifier si la notification existe déjà
            if (notificationRepository.existsByNotificationId(command.getNotificationId())) {
                log.info("Notification {} already exists, updating to SKIPPED", command.getNotificationId());
                notificationRepository.updateStatusByNotificationId(
                        command.getNotificationId(),
                        "SKIPPED",
                        reason
                );
                return;
            }

            NotificationEntity entity = NotificationEntity.builder()
                    .notificationId(command.getNotificationId())
                    .alertId(UUID.fromString(command.getAlertId()))
                    .recipientId(command.getRecipientUserId().isBlank() ? null : UUID.fromString(command.getRecipientUserId()))
                    .channel(command.getChannel().name())
                    .subject(command.getSubject())
                    .message(command.getMessage())
                    .status("SKIPPED")
                    .failureReason(reason)
                    .sentAt(null)
                    .createdAt(Instant.now())
                    .updatedAt(Instant.now())
                    .retryCount(0)
                    .maxRetries(3)
                    .build();

            notificationRepository.save(entity);
            log.info("Notification {} recorded as SKIPPED: {}", command.getNotificationId(), reason);
        } catch (Exception e) {
            log.warn("Failed to record skipped notification {}: {}", command.getNotificationId(), e.getMessage());
        }
    }

    private void updateAlertStatus(String alertId, String status) {
        try {
            alertRepository.findById(UUID.fromString(alertId))
                    .ifPresent(alert -> {
                        alert.setStatus(status);
                        alert.setNotifiedAt(Instant.now());
                        alert.setUpdatedAt(Instant.now());
                        alertRepository.save(alert);
                    });
        } catch (Exception e) {
            log.warn("Failed to update alert {} status: {}", alertId, e.getMessage());
        }
    }
}