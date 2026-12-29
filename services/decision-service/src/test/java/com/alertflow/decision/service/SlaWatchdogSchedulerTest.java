package com.alertflow.decision.service;

import com.alertflow.decision.client.DestinationResolverClient;
import com.alertflow.decision.entity.AlertAssignmentEntity;
import com.alertflow.decision.entity.AlertEntity;
import com.alertflow.decision.entity.DepartmentEntity;
import com.alertflow.decision.messaging.DecisionKafkaProducer;
import com.alertflow.decision.model.AssignmentResult;
import com.alertflow.decision.repository.AlertAssignmentRepository;
import com.alertflow.decision.repository.AlertEventRepository;
import com.alertflow.decision.repository.AlertRepository;
import com.omninetworks.alerting.v1.Alert;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SlaWatchdogSchedulerTest {

    @Mock
    private AlertRepository alertRepository;

    @Mock
    private AlertAssignmentRepository alertAssignmentRepository;

    @Mock
    private AlertEventRepository alertEventRepository;

    @Mock
    private DestinationResolverClient destinationResolverClient;

    @Mock
    private DecisionKafkaProducer decisionKafkaProducer;

    @InjectMocks
    private SlaWatchdogScheduler scheduler;

    @Test
    void shouldEscalateWhenSlaIsBreached() {
        UUID alertId = UUID.randomUUID();
        UUID initialUserId = UUID.randomUUID();
        UUID nextUserId = UUID.randomUUID();

        AlertEntity alert = new AlertEntity();
        alert.setId(alertId);
        alert.setCorrelationId(UUID.randomUUID());
        alert.setTitle("High Latency Incident");
        alert.setStatus("ASSIGNED");
        alert.setSeverity("CRITICAL");
        alert.setTier("TIER_3_CRITICAL");
        alert.setEscalationLevel(1);
        alert.setSlaDurationSeconds(300); // 5 min SLA

        AlertAssignmentEntity previousAssignment = AlertAssignmentEntity.builder()
                .id(UUID.randomUUID())
                .alertId(alertId)
                .assignedUserId(initialUserId)
                .escalationLevel(1)
                .outcome("NOTIFIED")
                .assignedAt(Instant.now().minusSeconds(400)) // 400 seconds ago (SLA breached)
                .build();

        when(alertRepository.findActiveAlertsWithSla()).thenReturn(List.of(alert));
        when(alertAssignmentRepository.findByAlertIdOrderByAssignedAtAsc(alertId))
                .thenReturn(List.of(previousAssignment));
        when(alertAssignmentRepository.findTopByAlertIdOrderByAssignedAtDesc(alertId))
                .thenReturn(Optional.of(previousAssignment));

        when(destinationResolverClient.resolve(any(), eq(2)))
                .thenReturn(AssignmentResult.assigned(nextUserId.toString()));

        // ACT
        scheduler.checkSlaDeadlines();

        // ASSERT
        assertEquals("ESCALATED", alert.getStatus());
        assertEquals(2, alert.getEscalationLevel());
        assertEquals(nextUserId, alert.getAssignedUserId());

        verify(alertRepository).save(alert);
        verify(alertAssignmentRepository, atLeastOnce()).save(any(AlertAssignmentEntity.class));
        verify(alertEventRepository).save(argThat(event -> "SLA_BREACH_ESCALATED".equals(event.getEventType())));

        ArgumentCaptor<Alert> alertCaptor = ArgumentCaptor.forClass(Alert.class);
        verify(decisionKafkaProducer).publish(alertCaptor.capture());

        Alert publishedAlert = alertCaptor.getValue();
        assertEquals(alertId.toString(), publishedAlert.getId());
        assertEquals(2, publishedAlert.getDecision().getEscalationLevel());
        assertEquals(nextUserId.toString(), publishedAlert.getDecision().getAssignedUserId());
    }

    @Test
    void shouldNotEscalateWhenSlaIsNotYetBreached() {
        UUID alertId = UUID.randomUUID();

        AlertEntity alert = new AlertEntity();
        alert.setId(alertId);
        alert.setStatus("ASSIGNED");
        alert.setEscalationLevel(1);
        alert.setSlaDurationSeconds(300);

        AlertAssignmentEntity assignment = AlertAssignmentEntity.builder()
                .id(UUID.randomUUID())
                .alertId(alertId)
                .escalationLevel(1)
                .outcome("NOTIFIED")
                .assignedAt(Instant.now().minusSeconds(100)) // 100 seconds ago (200s remaining)
                .build();

        when(alertRepository.findActiveAlertsWithSla()).thenReturn(List.of(alert));
        when(alertAssignmentRepository.findByAlertIdOrderByAssignedAtAsc(alertId))
                .thenReturn(List.of(assignment));

        // ACT
        scheduler.checkSlaDeadlines();

        // ASSERT
        verify(destinationResolverClient, never()).resolve(any(), anyInt());
        verify(decisionKafkaProducer, never()).publish(any());
    }
}
