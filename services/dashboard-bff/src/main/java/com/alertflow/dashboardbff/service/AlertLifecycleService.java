package com.alertflow.dashboardbff.service;

import com.alertflow.dashboardbff.dto.AlertActionRequestDto;
import com.alertflow.dashboardbff.dto.AlertDetailsDto;
import com.alertflow.dashboardbff.dto.ReassignRequestDto;
import com.alertflow.dashboardbff.entity.Alert;
import com.alertflow.dashboardbff.entity.AlertAssignment;
import com.alertflow.dashboardbff.entity.AlertEvent;
import com.alertflow.dashboardbff.entity.AlertView;
import com.alertflow.dashboardbff.exception.AlertNotFoundException;
import com.alertflow.dashboardbff.exception.IllegalAlertStateException;
import com.alertflow.dashboardbff.repository.AlertAssignmentRepository;
import com.alertflow.dashboardbff.repository.AlertEventRepository;
import com.alertflow.dashboardbff.repository.AlertRepository;
import com.alertflow.dashboardbff.repository.AlertViewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertLifecycleService {

    private static final Set<String> TERMINAL_STATES = Set.of("CLOSED", "REJECTED", "DUPLICATE_MERGED");

    private final AlertRepository alertRepository;
    private final AlertAssignmentRepository alertAssignmentRepository;
    private final AlertEventRepository alertEventRepository;
    private final AlertViewRepository alertViewRepository;
    private final AlertQueryService alertQueryService;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public AlertDetailsDto acknowledge(UUID alertId, AlertActionRequestDto request) {
        Alert alert = findAlert(alertId);

        if (TERMINAL_STATES.contains(alert.getStatus())) {
            throw new IllegalAlertStateException("Cannot acknowledge alert in terminal state: " + alert.getStatus());
        }

        Instant now = Instant.now();
        alert.setStatus("ACKNOWLEDGED");
        if (alert.getAcknowledgedAt() == null) {
            alert.setAcknowledgedAt(now);
        }
        if (request != null && request.getOperatorId() != null) {
            alert.setAssignedUserId(request.getOperatorId());
        }
        alert.setUpdatedAt(now);
        alertRepository.save(alert);

        alertAssignmentRepository.findTopByAlertIdOrderByAssignedAtDesc(alertId).ifPresent(assignment -> {
            assignment.setOutcome("ACKNOWLEDGED");
            assignment.setOutcomeAt(now);
            alertAssignmentRepository.save(assignment);
        });

        String actor = resolveActor(request, "Operator");
        String detail = (request != null && request.getNote() != null && !request.getNote().isBlank())
                ? request.getNote()
                : "Alert acknowledged by operator";

        recordEvent(alertId, "ALERT_ACKNOWLEDGED", actor, detail, now);
        broadcastAlertUpdate(alertId);

        log.info("Alert {} acknowledged by {}", alertId, actor);
        return alertQueryService.getAlertDetails(alertId);
    }

    @Transactional
    public AlertDetailsDto startWork(UUID alertId, AlertActionRequestDto request) {
        Alert alert = findAlert(alertId);

        if (TERMINAL_STATES.contains(alert.getStatus())) {
            throw new IllegalAlertStateException("Cannot start work on alert in terminal state: " + alert.getStatus());
        }

        Instant now = Instant.now();
        if (alert.getAcknowledgedAt() == null) {
            alert.setAcknowledgedAt(now);
        }
        alert.setStatus("IN_PROGRESS");
        if (request != null && request.getOperatorId() != null) {
            alert.setAssignedUserId(request.getOperatorId());
        }
        alert.setUpdatedAt(now);
        alertRepository.save(alert);

        String actor = resolveActor(request, "Operator");
        String detail = (request != null && request.getNote() != null && !request.getNote().isBlank())
                ? request.getNote()
                : "Operator started working on incident";

        recordEvent(alertId, "ALERT_IN_PROGRESS", actor, detail, now);
        broadcastAlertUpdate(alertId);

        log.info("Alert {} marked IN_PROGRESS by {}", alertId, actor);
        return alertQueryService.getAlertDetails(alertId);
    }

    @Transactional
    public AlertDetailsDto resolve(UUID alertId, AlertActionRequestDto request) {
        Alert alert = findAlert(alertId);

        if ("CLOSED".equalsIgnoreCase(alert.getStatus())) {
            throw new IllegalAlertStateException("Alert is already closed");
        }

        Instant now = Instant.now();
        alert.setStatus("RESOLVED");
        alert.setResolvedAt(now);
        if (request != null && request.getOperatorId() != null) {
            alert.setResolvedBy(request.getOperatorId());
        }
        String note = (request != null && request.getNote() != null && !request.getNote().isBlank())
                ? request.getNote()
                : "Incident resolved";
        alert.setResolutionNote(note);
        alert.setUpdatedAt(now);
        alertRepository.save(alert);

        String actor = resolveActor(request, "Operator");
        recordEvent(alertId, "ALERT_RESOLVED", actor, "Resolution note: " + note, now);
        broadcastAlertUpdate(alertId);

        log.info("Alert {} resolved by {}: {}", alertId, actor, note);
        return alertQueryService.getAlertDetails(alertId);
    }

    @Transactional
    public AlertDetailsDto close(UUID alertId, AlertActionRequestDto request) {
        Alert alert = findAlert(alertId);

        if (!"RESOLVED".equalsIgnoreCase(alert.getStatus())) {
            throw new IllegalAlertStateException("Only resolved alerts can be closed. Current status: " + alert.getStatus());
        }

        Instant now = Instant.now();
        alert.setStatus("CLOSED");
        alert.setClosedAt(now);
        alert.setUpdatedAt(now);
        alertRepository.save(alert);

        String actor = resolveActor(request, "Supervisor");
        String detail = (request != null && request.getNote() != null && !request.getNote().isBlank())
                ? request.getNote()
                : "Incident closed after validation";

        recordEvent(alertId, "ALERT_CLOSED", actor, detail, now);
        broadcastAlertUpdate(alertId);

        log.info("Alert {} closed by {}", alertId, actor);
        return alertQueryService.getAlertDetails(alertId);
    }

    @Transactional
    public AlertDetailsDto reassign(UUID alertId, ReassignRequestDto request) {
        if (request == null || request.getTargetUserId() == null) {
            throw new IllegalArgumentException("targetUserId must not be null for reassignment");
        }

        Alert alert = findAlert(alertId);

        if (TERMINAL_STATES.contains(alert.getStatus())) {
            throw new IllegalAlertStateException("Cannot reassign alert in terminal state: " + alert.getStatus());
        }

        Instant now = Instant.now();
        alert.setAssignedUserId(request.getTargetUserId());
        alert.setStatus("ASSIGNED");
        alert.setUpdatedAt(now);
        alertRepository.save(alert);

        AlertAssignment newAssignment = AlertAssignment.builder()
                .alertId(alertId)
                .assignedUserId(request.getTargetUserId())
                .escalationLevel(alert.getEscalationLevel())
                .outcome("NOTIFIED")
                .assignedAt(now)
                .build();
        alertAssignmentRepository.save(newAssignment);

        String actor = (request.getOperatorName() != null && !request.getOperatorName().isBlank())
                ? request.getOperatorName()
                : "Manager";

        String targetName = (request.getTargetUserName() != null && !request.getTargetUserName().isBlank())
                ? request.getTargetUserName()
                : request.getTargetUserId().toString();

        String reason = (request.getReason() != null && !request.getReason().isBlank())
                ? request.getReason()
                : "Manual reassignment";

        String detail = String.format("Reassigned to %s. Reason: %s", targetName, reason);
        recordEvent(alertId, "ALERT_REASSIGNED", actor, detail, now);
        broadcastAlertUpdate(alertId);

        log.info("Alert {} reassigned to {} by {}", alertId, targetName, actor);
        return alertQueryService.getAlertDetails(alertId);
    }

    @Transactional
    public void recordView(UUID alertId, UUID viewerId, String viewerName) {
        if (alertId == null || viewerId == null) {
            return;
        }

        Instant now = Instant.now();
        AlertView view = AlertView.builder()
                .alertId(alertId)
                .viewedBy(viewerId)
                .viewedAt(now)
                .build();
        alertViewRepository.save(view);

        String actor = (viewerName != null && !viewerName.isBlank()) ? viewerName : "User " + viewerId;
        recordEvent(alertId, "ALERT_VIEWED", actor, "Alert inspected in dashboard", now);
    }

    private Alert findAlert(UUID alertId) {
        return alertRepository.findById(alertId)
                .orElseThrow(() -> new AlertNotFoundException(alertId));
    }

    private String resolveActor(AlertActionRequestDto request, String defaultActor) {
        if (request != null && request.getOperatorName() != null && !request.getOperatorName().isBlank()) {
            return request.getOperatorName();
        }
        return defaultActor;
    }

    private void recordEvent(UUID alertId, String eventType, String actor, String detail, Instant occurredAt) {
        AlertEvent event = AlertEvent.builder()
                .alertId(alertId)
                .eventType(eventType)
                .actor(actor)
                .detail(detail)
                .occurredAt(occurredAt)
                .build();
        alertEventRepository.save(event);
    }

    private void broadcastAlertUpdate(UUID alertId) {
        try {
            AlertDetailsDto details = alertQueryService.getAlertDetails(alertId);
            messagingTemplate.convertAndSend("/topic/alerts", details);
            messagingTemplate.convertAndSend("/topic/alerts/" + alertId, details);
        } catch (Exception e) {
            log.warn("Failed to broadcast WebSocket update for alert {}: {}", alertId, e.getMessage());
        }
    }
}
