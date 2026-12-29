package com.alertflow.notification.service;

import com.alertflow.notification.idempotency.NotificationIdempotencyService;
import com.alertflow.notification.model.NotificationContext;
import com.omninetworks.alerting.v1.NotificationChannelType;
import com.omninetworks.alerting.v1.NotificationCommand;
import com.omninetworks.alerting.v1.Severity;
import com.omninetworks.alerting.v1.ConfidentialityLevel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationOrchestratorTest {

    @Mock private NotificationChannelRouter channelRouter;
    @Mock private NotificationIdempotencyService idempotencyService;
    @Mock private NotificationPersistenceService persistenceService;
    @InjectMocks private NotificationOrchestrator orchestrator;

    @Test
    void shouldThrowExceptionWhenCommandIsNull() {
        assertThrows(RuntimeException.class, () -> orchestrator.process(null));
    }

    @Test
    void shouldSkipIfAlreadyProcessed() {
        NotificationCommand command = NotificationCommand.newBuilder().setNotificationId("id-1").build();
        when(idempotencyService.alreadyProcessed("id-1")).thenReturn(true);

        orchestrator.process(command);

        verify(channelRouter, never()).route(any());
        verify(persistenceService, never()).recordAttempt(any(), anyBoolean(), any());
    }

    @Test
    void shouldSkipIfChannelDisabled() {
        NotificationCommand command = NotificationCommand.newBuilder()
                .setNotificationId("id-2")
                .setRecipientUserId("user-123") // <--- AJOUTÉ ICI
                .setChannel(NotificationChannelType.EMAIL)
                .setAlertId("alert-1")
                .setSeverity(Severity.MAJOR) // Ajouté au cas où il le valide aussi
                .setConfidentialityLevel(ConfidentialityLevel.INTERNAL) // Ajouté au cas où
                .build();

        when(idempotencyService.alreadyProcessed("id-2")).thenReturn(false);
        when(channelRouter.isChannelEnabled(NotificationChannelType.EMAIL)).thenReturn(false);

        orchestrator.process(command);

        verify(persistenceService).recordSkipped(eq(command), contains("disabled"));
        verify(idempotencyService).markAsProcessed("id-2");
    }

    @Test
    void shouldSendNotificationAndRecordSuccess() {
        NotificationCommand command = NotificationCommand.newBuilder()
                .setNotificationId("id-3")
                .setRecipientUserId("user-123") // <--- AJOUTÉ ICI
                .setChannel(NotificationChannelType.WEBSOCKET)
                .setAlertId("alert-2")
                .setSeverity(Severity.MAJOR)
                .setConfidentialityLevel(ConfidentialityLevel.INTERNAL)
                .build();

        when(idempotencyService.alreadyProcessed("id-3")).thenReturn(false);
        when(channelRouter.isChannelEnabled(NotificationChannelType.WEBSOCKET)).thenReturn(true);

        orchestrator.process(command);

        verify(channelRouter).route(any(NotificationContext.class));
        verify(persistenceService).recordAttempt(eq(command), eq(true), isNull());
        verify(idempotencyService).markAsProcessed("id-3");
    }
}