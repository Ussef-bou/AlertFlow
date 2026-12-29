package com.alertflow.decision.service;

import com.alertflow.decision.client.DestinationResolverClient;
import com.alertflow.decision.entity.AlertAssignmentEntity;
import com.alertflow.decision.entity.AlertEntity;
import com.alertflow.decision.entity.AlertEventEntity;
import com.alertflow.decision.messaging.DecisionKafkaProducer;
import com.alertflow.decision.model.AssignmentResult;
import com.alertflow.decision.repository.AlertAssignmentRepository;
import com.alertflow.decision.repository.AlertEventRepository;
import com.alertflow.decision.repository.AlertRepository;
import com.omninetworks.alerting.v1.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SlaWatchdogScheduler {

    private static final int MAX_ESCALATION_LEVEL = 5;

    private final AlertRepository alertRepository;
    private final AlertAssignmentRepository alertAssignmentRepository;
    private final AlertEventRepository alertEventRepository;
    private final DestinationResolverClient destinationResolverClient;
    private final DecisionKafkaProducer decisionKafkaProducer;

    @Scheduled(fixedDelayString = "${sla.watchdog.fixed-delay-ms:15000}")
    @Transactional
    public void checkSlaDeadlines() {
        List<AlertEntity> activeAlerts = alertRepository.findActiveAlertsWithSla();
        if (activeAlerts.isEmpty()) {
            return;
        }

        Instant now = Instant.now();
        for (AlertEntity alert : activeAlerts) {
            try {
                processAlertSla(alert, now);
            } catch (Exception e) {
                log.error("Failed to process SLA watchdog for alert {}", alert.getId(), e);
            }
        }
    }

    private void processAlertSla(AlertEntity alert, Instant now) {
        List<AlertAssignmentEntity> assignments =
                alertAssignmentRepository.findByAlertIdOrderByAssignedAtAsc(alert.getId());

        Instant startedAt = assignments.stream()
                .map(AlertAssignmentEntity::getAssignedAt)
                .min(Instant::compareTo)
                .orElse(alert.getReceivedAt());

        if (startedAt == null) {
            return;
        }

        Instant deadline = startedAt.plusSeconds(alert.getSlaDurationSeconds());
        if (!now.isAfter(deadline)) {
            // SLA not yet breached
            return;
        }

        int currentLevel = (alert.getEscalationLevel() != null) ? alert.getEscalationLevel() : 1;
        if (currentLevel >= MAX_ESCALATION_LEVEL) {
            log.warn("Alert {} breached SLA but already at MAX_ESCALATION_LEVEL ({})", alert.getId(), currentLevel);
            return;
        }

        int nextLevel = currentLevel + 1;
        log.warn("SLA BREACH detected for alert {}: startedAt={}, deadline={}, currentLevel={}, nextLevel={}",
                alert.getId(), startedAt, deadline, currentLevel, nextLevel);

        // 1. Mark previous assignment as TIMED_OUT
        alertAssignmentRepository.findTopByAlertIdOrderByAssignedAtDesc(alert.getId()).ifPresent(prev -> {
            prev.setOutcome("TIMED_OUT");
            alertAssignmentRepository.save(prev);
        });

        // 2. Resolve destination for next escalation level
        String departmentName = (alert.getDepartment() != null) ? alert.getDepartment().getName() : "";
        AssignmentResult resolution = destinationResolverClient.resolve(departmentName, nextLevel);

        UUID newAssigneeId = null;
        if (resolution.assigned() && resolution.assignedUserId() != null && !resolution.assignedUserId().isBlank()) {
            newAssigneeId = UUID.fromString(resolution.assignedUserId());
        } else if (!resolution.fallbackUserIds().isEmpty()) {
            newAssigneeId = UUID.fromString(resolution.fallbackUserIds().get(0));
        }

        // 3. Update alert in PostgreSQL
        alert.setEscalationLevel(nextLevel);
        alert.setStatus("ESCALATED");
        alert.setAssignedUserId(newAssigneeId);
        alert.setUpdatedAt(now);
        alertRepository.save(alert);

        // 4. Log new assignment attempt
        AlertAssignmentEntity newAssignment = AlertAssignmentEntity.builder()
                .alertId(alert.getId())
                .assignedUserId(newAssigneeId)
                .escalationLevel(nextLevel)
                .outcome(newAssigneeId != null ? "NOTIFIED" : "SKIPPED_UNAVAILABLE")
                .assignedAt(now)
                .build();
        alertAssignmentRepository.save(newAssignment);

        // 5. Record audit event in alert_events
        String detail = String.format("SLA breached (deadline: %ds). Auto-escalated from Level %d to Level %d%s",
                alert.getSlaDurationSeconds(),
                currentLevel,
                nextLevel,
                newAssigneeId != null ? " (assigned: " + newAssigneeId + ")" : " (no operator available)");

        AlertEventEntity event = AlertEventEntity.builder()
                .alertId(alert.getId())
                .eventType("SLA_BREACH_ESCALATED")
                .actor("SYSTEM_SLA_WATCHDOG")
                .detail(detail)
                .occurredAt(now)
                .build();
        alertEventRepository.save(event);

        // 6. Produce escalated alert to Kafka "routed-notifications"
        publishEscalatedAlert(alert, departmentName, nextLevel, newAssigneeId);
    }

    private void publishEscalatedAlert(AlertEntity alert, String departmentName, int nextLevel, UUID newAssigneeId) {
        Alert.Builder alertBuilder = Alert.newBuilder()
                .setId(alert.getId().toString())
                .setCorrelationId(alert.getCorrelationId() != null
                        ? alert.getCorrelationId().toString()
                        : alert.getId().toString())
                .setTitle(alert.getTitle() != null ? alert.getTitle() : "Alert " + alert.getId())
                .setStatus(AlertStatus.ESCALATED);

        if (departmentName != null && !departmentName.isBlank()) {
            alertBuilder.setDepartment(departmentName);
        }

        Severity sev = Severity.CRITICAL;
        if (alert.getSeverity() != null) {
            try {
                sev = Severity.valueOf(alert.getSeverity());
            } catch (Exception ignored) {
            }
        }
        alertBuilder.setClassification(ClassificationResult.newBuilder().setSeverity(sev).build());

        DecisionResult.Builder decisionBuilder = DecisionResult.newBuilder()
                .setEscalationLevel(nextLevel);

        if (alert.getTier() != null) {
            try {
                decisionBuilder.setTier(Tier.valueOf(alert.getTier()));
            } catch (Exception ignored) {
            }
        }
        if (alert.getCriticalityLevelApplied() != null) {
            try {
                decisionBuilder.setCriticalityLevelApplied(CriticalityLevel.valueOf(alert.getCriticalityLevelApplied()));
            } catch (Exception ignored) {
            }
        }
        if (alert.getCorrelatedApplied() != null) {
            decisionBuilder.setCorrelatedApplied(alert.getCorrelatedApplied());
        }
        if (newAssigneeId != null) {
            decisionBuilder.setAssignedUserId(newAssigneeId.toString());
        }

        alertBuilder.setDecision(decisionBuilder.build());
        decisionKafkaProducer.publish(alertBuilder.build());
        log.info("Published escalated alert {} (level {}) to Kafka", alert.getId(), nextLevel);
    }
}
