package com.alertflow.dashboardbff.service;

import com.alertflow.dashboardbff.dto.*;
import com.alertflow.dashboardbff.entity.Alert;
import com.alertflow.dashboardbff.entity.AlertAssignment;
import com.alertflow.dashboardbff.entity.AlertEvent;
import com.alertflow.dashboardbff.entity.ClassificationResult;
import com.alertflow.dashboardbff.entity.Notification;
import com.alertflow.dashboardbff.exception.AlertNotFoundException;
import com.alertflow.dashboardbff.mapper.AlertMapper;
import com.alertflow.dashboardbff.repository.AlertAssignmentRepository;
import com.alertflow.dashboardbff.repository.AlertEventRepository;
import com.alertflow.dashboardbff.repository.AlertRepository;
import com.alertflow.dashboardbff.repository.ClassificationResultRepository;
import com.alertflow.dashboardbff.repository.NotificationRepository;
import com.alertflow.dashboardbff.specification.AlertSpecifications;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Read-only aggregation of alert data for the dashboard.
 *
 * Timeline combines reconstructed events with explicit audit events from alert_events.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AlertQueryService {

    private final AlertRepository alertRepository;
    private final AlertAssignmentRepository alertAssignmentRepository;
    private final AlertEventRepository alertEventRepository;
    private final NotificationRepository notificationRepository;
    private final ClassificationResultRepository classificationResultRepository;
    private final AlertMapper alertMapper;
    private final ObjectMapper objectMapper;

    public PageResponseDto<AlertDto> listAlerts(String search, String severity, String department,
                                                 String status, Boolean unassigned, Pageable pageable) {
        Page<Alert> page = alertRepository.findAll(
                AlertSpecifications.withFilters(search, severity, department, status, unassigned),
                pageable
        );

        List<AlertDto> content = page.getContent().stream()
                .map(alert -> alertMapper.toDto(alert, alertAssignmentRepository.findByAlertIdOrderByAssignedAtAsc(alert.getId())))
                .toList();

        return PageResponseDto.from(new org.springframework.data.domain.PageImpl<>(content, pageable, page.getTotalElements()));
    }

    /** Alerts currently breaching their SLA - powers the SLA widget on the Overview page. */
    public List<AlertDto> listSlaBreached() {
        return alertRepository.findSlaBreached().stream()
                .map(alert -> alertMapper.toDto(alert, alertAssignmentRepository.findByAlertIdOrderByAssignedAtAsc(alert.getId())))
                .toList();
    }

    public List<AlertDto> listUnassigned() {
        return alertRepository.findUnassigned().stream()
                .map(alert -> alertMapper.toDto(alert, alertAssignmentRepository.findByAlertIdOrderByAssignedAtAsc(alert.getId())))
                .toList();
    }

    public AlertDetailsDto getAlertDetails(UUID alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new AlertNotFoundException(alertId));

        List<AlertAssignment> assignments = alertAssignmentRepository.findByAlertIdOrderByAssignedAtAsc(alertId);
        List<Notification> notifications = notificationRepository.findByAlertIdOrderByCreatedAtAsc(alertId);
        List<ClassificationResult> classifications = classificationResultRepository.findByAlertIdOrderByCreatedAtAsc(alertId);
        ClassificationResult latestClassification = classifications.isEmpty()
                ? null
                : classifications.get(classifications.size() - 1);

        return AlertDetailsDto.builder()
                .id(alert.getId())
                .title(alert.getTitle())
                .description(alert.getDescription())
                .departmentName(alert.getDepartment() != null ? alert.getDepartment().getName() : null)
                .sourceName(alert.getSource() != null ? alert.getSource().getName() : null)
                .status(alert.getStatus())
                .receivedAt(alert.getReceivedAt())
                .classification(toClassificationDetails(latestClassification))
                .decision(toDecisionDetails(alert))
                .sla(toSla(alert, assignments))
                .assignments(assignments.stream().map(this::toAssignmentDto).toList())
                .notifications(notifications.stream().map(this::toNotificationDto).toList())
                .timeline(buildTimeline(alert, latestClassification, assignments, notifications))
                .build();
    }

    private ClassificationDetailsDto toClassificationDetails(ClassificationResult result) {
        if (result == null) {
            return null;
        }
        Map<String, Object> features = Map.of();
        if (result.getTopFeatures() != null) {
            try {
                features = objectMapper.readValue(result.getTopFeatures(), new TypeReference<Map<String, Object>>() {
                });
            } catch (Exception e) {
                log.warn("Could not parse top_features JSON for classification_result {}: {}", result.getId(), e.getMessage());
            }
        }
        return ClassificationDetailsDto.builder()
                .severity(result.getSeverity())
                .confidence(result.getConfidence())
                .modelVersion(result.getModelVersion())
                .usedFallback(result.isUsedFallback())
                .topFeatures(features)
                .build();
    }

    private DecisionDetailsDto toDecisionDetails(Alert alert) {
        return DecisionDetailsDto.builder()
                .severity(alert.getSeverity())
                .criticalityLevelApplied(alert.getCriticalityLevelApplied())
                .correlatedApplied(alert.getCorrelatedApplied())
                .tier(alert.getTier())
                .assignedToName(alert.getAssignedUser() != null ? alert.getAssignedUser().getFullName() : null)
                .escalationLevel(alert.getEscalationLevel())
                .status(alert.getStatus())
                .build();
    }

    private SlaDto toSla(Alert alert, List<AlertAssignment> assignments) {
        Instant startedAt = assignments.stream()
                .map(AlertAssignment::getAssignedAt)
                .min(Instant::compareTo)
                .orElse(null);

        if (alert.getSlaDurationSeconds() == null || startedAt == null) {
            return SlaDto.builder()
                    .durationSeconds(alert.getSlaDurationSeconds())
                    .startedAt(startedAt)
                    .remainingSeconds(0)
                    .breached(false)
                    .status("NOT_STARTED")
                    .build();
        }

        Instant deadline = startedAt.plusSeconds(alert.getSlaDurationSeconds());
        boolean terminal = List.of("RESOLVED", "CLOSED", "REJECTED", "DUPLICATE_MERGED").contains(alert.getStatus());
        long remaining = deadline.getEpochSecond() - Instant.now().getEpochSecond();
        boolean breached = !terminal && remaining < 0;

        String slaStatus;
        if (terminal) {
            slaStatus = "CLOSED";
        } else if (breached) {
            slaStatus = "BREACHED";
        } else {
            slaStatus = "ON_TRACK";
        }

        return SlaDto.builder()
                .durationSeconds(alert.getSlaDurationSeconds())
                .startedAt(startedAt)
                .remainingSeconds(Math.max(remaining, 0))
                .breached(breached)
                .status(slaStatus)
                .build();
    }

    private AssignmentDto toAssignmentDto(AlertAssignment assignment) {
        return AssignmentDto.builder()
                .assignedToName(assignment.getAssignedUser() != null ? assignment.getAssignedUser().getFullName() : null)
                .escalationLevel(assignment.getEscalationLevel())
                .outcome(assignment.getOutcome())
                .assignedAt(assignment.getAssignedAt())
                .outcomeAt(assignment.getOutcomeAt())
                .build();
    }

    private NotificationDto toNotificationDto(Notification notification) {
        return NotificationDto.builder()
                .recipientName(notification.getRecipient() != null ? notification.getRecipient().getFullName() : null)
                .channel(notification.getChannel())
                .status(notification.getStatus())
                .createdAt(notification.getCreatedAt())
                .sentAt(notification.getSentAt())
                .build();
    }

    private List<TimelineEventDto> buildTimeline(Alert alert,
                                                  ClassificationResult classification,
                                                  List<AlertAssignment> assignments,
                                                  List<Notification> notifications) {
        List<TimelineEventDto> events = new ArrayList<>();

        events.add(TimelineEventDto.builder()
                .eventType("ALERT_RECEIVED")
                .label("Alert received")
                .occurredAt(alert.getReceivedAt())
                .detail(alert.getSourceTypeSnapshot())
                .build());

        if (classification != null) {
            events.add(TimelineEventDto.builder()
                    .eventType("CLASSIFICATION_COMPLETED")
                    .label("Classification completed")
                    .occurredAt(classification.getCreatedAt())
                    .detail("severity=%s confidence=%.1f%% model=%s".formatted(
                            classification.getSeverity(),
                            classification.getConfidence() != null ? classification.getConfidence().doubleValue() * 100 : 0,
                            classification.getModelVersion()))
                    .build());
        }

        for (AlertAssignment assignment : assignments) {
            events.add(TimelineEventDto.builder()
                    .eventType("ASSIGNMENT_ATTEMPT")
                    .label("assigned".equalsIgnoreCase(assignment.getOutcome())
                            ? "Operator assigned"
                            : "Assignment attempt: " + assignment.getOutcome())
                    .occurredAt(assignment.getAssignedAt())
                    .detail("escalationLevel=%d outcome=%s%s".formatted(
                            assignment.getEscalationLevel(),
                            assignment.getOutcome(),
                            assignment.getAssignedUser() != null ? " assignee=" + assignment.getAssignedUser().getFullName() : ""))
                    .build());
        }

        for (Notification notification : notifications) {
            Instant at = notification.getSentAt() != null ? notification.getSentAt() : notification.getCreatedAt();
            events.add(TimelineEventDto.builder()
                    .eventType("NOTIFICATION_" + notification.getStatus())
                    .label("Notification " + notification.getStatus().toLowerCase())
                    .occurredAt(at)
                    .detail("channel=" + notification.getChannel())
                    .build());
        }

        List<AlertEvent> recordedEvents = alertEventRepository.findByAlertIdOrderByOccurredAtAsc(alert.getId());
        Set<String> recordedTypes = recordedEvents.stream().map(AlertEvent::getEventType).collect(Collectors.toSet());

        for (AlertEvent recorded : recordedEvents) {
            events.add(TimelineEventDto.builder()
                    .eventType(recorded.getEventType())
                    .label(formatEventLabel(recorded.getEventType(), recorded.getActor()))
                    .occurredAt(recorded.getOccurredAt())
                    .detail(recorded.getDetail())
                    .build());
        }

        if (!recordedTypes.contains("ALERT_ACKNOWLEDGED") && alert.getAcknowledgedAt() != null) {
            events.add(TimelineEventDto.builder()
                    .eventType("ALERT_ACKNOWLEDGED")
                    .label("Alert acknowledged")
                    .occurredAt(alert.getAcknowledgedAt())
                    .detail(null)
                    .build());
        }

        if (!recordedTypes.contains("ALERT_RESOLVED") && alert.getResolvedAt() != null) {
            events.add(TimelineEventDto.builder()
                    .eventType("ALERT_RESOLVED")
                    .label("Alert resolved")
                    .occurredAt(alert.getResolvedAt())
                    .detail(alert.getResolutionNote())
                    .build());
        }

        if (!recordedTypes.contains("ALERT_CLOSED") && alert.getClosedAt() != null) {
            events.add(TimelineEventDto.builder()
                    .eventType("ALERT_CLOSED")
                    .label("Alert closed")
                    .occurredAt(alert.getClosedAt())
                    .detail(null)
                    .build());
        }

        return events.stream()
                .sorted((a, b) -> {
                    if (a.occurredAt() == null) return 1;
                    if (b.occurredAt() == null) return -1;
                    return a.occurredAt().compareTo(b.occurredAt());
                })
                .toList();
    }

    private String formatEventLabel(String eventType, String actor) {
        String actorSuffix = (actor != null && !actor.isBlank()) ? " by " + actor : "";
        return switch (eventType) {
            case "ALERT_ACKNOWLEDGED" -> "Alert acknowledged" + actorSuffix;
            case "ALERT_IN_PROGRESS" -> "In progress" + actorSuffix;
            case "ALERT_RESOLVED" -> "Alert resolved" + actorSuffix;
            case "ALERT_CLOSED" -> "Alert closed" + actorSuffix;
            case "ALERT_REASSIGNED" -> "Alert reassigned" + actorSuffix;
            case "ALERT_VIEWED" -> "Alert viewed" + actorSuffix;
            case "SLA_BREACH_ESCALATED" -> "SLA breach - auto escalated" + actorSuffix;
            default -> eventType.replace('_', ' ') + actorSuffix;
        };
    }
}
