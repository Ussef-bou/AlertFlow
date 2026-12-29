package com.alertflow.notification.service;

import com.alertflow.notification.entity.NotificationEntity;

import com.alertflow.notification.repository.AlertRepository;
import com.alertflow.notification.repository.NotificationRepository;
import com.omninetworks.alerting.v1.NotificationChannelType;
import com.omninetworks.alerting.v1.NotificationCommand;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationPersistenceServiceTest {

    @Mock private NotificationRepository notificationRepository;
    @Mock private AlertRepository alertRepository;
    @InjectMocks private NotificationPersistenceService persistenceService;

    @Test
    void shouldRecordSuccessAndUpdateAlertStatus() {
        // ARRANGE
        UUID alertId = UUID.randomUUID();
        NotificationCommand command = NotificationCommand.newBuilder()
                .setNotificationId("notif-1")
                .setAlertId(alertId.toString())
                .setRecipientUserId(UUID.randomUUID().toString())
                .setChannel(NotificationChannelType.EMAIL)
                .build();

        // ACT
        persistenceService.recordAttempt(command, true, null);

        // ASSERT
        ArgumentCaptor<NotificationEntity> captor = ArgumentCaptor.forClass(NotificationEntity.class);
        verify(notificationRepository).save(captor.capture());
        
        NotificationEntity savedEntity = captor.getValue();
        assertEquals("SENT", savedEntity.getStatus());
        assertEquals("notif-1", savedEntity.getNotificationId());
        assertEquals(alertId, savedEntity.getAlertId());
        
        // Vérifie qu'on a essayé de mettre à jour l'alerte
        verify(alertRepository).findById(alertId);
    }

    @Test
    void shouldRecordFailure() {
        // ARRANGE
        NotificationCommand command = NotificationCommand.newBuilder()
                .setNotificationId("notif-2")
                .setAlertId(UUID.randomUUID().toString())
                .setRecipientUserId(UUID.randomUUID().toString())
                .build();

        // ACT
        persistenceService.recordAttempt(command, false, "SMTP Timeout");

        // ASSERT
        ArgumentCaptor<NotificationEntity> captor = ArgumentCaptor.forClass(NotificationEntity.class);
        verify(notificationRepository).save(captor.capture());
        
        NotificationEntity savedEntity = captor.getValue();
        assertEquals("FAILED", savedEntity.getStatus());
        assertEquals("SMTP Timeout", savedEntity.getFailureReason());
    }
}