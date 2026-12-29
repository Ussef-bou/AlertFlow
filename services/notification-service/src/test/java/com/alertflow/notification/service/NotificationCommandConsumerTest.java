package com.alertflow.notification.consumer;

import com.alertflow.notification.exception.ChannelDisabledException;
import com.alertflow.notification.exception.NotificationProcessingException;
import com.alertflow.notification.service.NotificationOrchestrator;
import com.omninetworks.alerting.v1.NotificationCommand;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.Acknowledgment;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationCommandConsumerTest {

    @Mock private NotificationOrchestrator orchestrator;
    @Mock private Acknowledgment acknowledgment;
    @InjectMocks private NotificationCommandConsumer consumer;

    @Test
    void shouldAcknowledgeOnSuccess() throws Exception {
        NotificationCommand command = NotificationCommand.newBuilder().setNotificationId("1").build();
        byte[] payload = command.toByteArray();

        consumer.consume(payload, acknowledgment);

        verify(orchestrator).process(any());
        verify(acknowledgment).acknowledge();
    }

    @Test
    void shouldAcknowledgeWhenChannelIsDisabled() throws Exception {
        NotificationCommand command = NotificationCommand.newBuilder().setNotificationId("2").build();
        byte[] payload = command.toByteArray();

        doThrow(new ChannelDisabledException("Disabled")).when(orchestrator).process(any());

        consumer.consume(payload, acknowledgment);

        verify(acknowledgment).acknowledge(); // On acquitte pour ne pas bloquer Kafka
    }

    @Test
    void shouldThrowExceptionOnRetryableError() throws Exception {
        NotificationCommand command = NotificationCommand.newBuilder().setNotificationId("3").build();
        byte[] payload = command.toByteArray();

        // Simule une erreur retryable
        doThrow(new NotificationProcessingException("Error", new RuntimeException(), true))
                .when(orchestrator).process(any());

        assertThrows(NotificationProcessingException.class, () -> consumer.consume(payload, acknowledgment));
        verify(acknowledgment, never()).acknowledge(); // On n'acquitte pas -> Kafka va retry
    }
}