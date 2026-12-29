package com.alertflow.dashboardbff.mapper;

import com.alertflow.dashboardbff.dto.AlertDto;
import com.alertflow.dashboardbff.entity.Alert;
import com.alertflow.dashboardbff.entity.AlertAssignment;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
public class AlertMapper {

    /**
     * Maps a single alert to its table-row DTO. The SLA start instant is the first
     * assignment attempt for the alert (see AlertRepository#findSlaBreached for the
     * rationale); assignments must be pre-fetched by the caller to avoid N+1 queries
     * when mapping a page of alerts.
     */
    public AlertDto toDto(Alert alert, List<AlertAssignment> assignmentsForAlert) {
        boolean unassigned = alert.getAssignedUserId() == null && alert.getAssignedAutomationId() == null;

        Optional<Instant> slaStartedAt = assignmentsForAlert.stream()
                .map(AlertAssignment::getAssignedAt)
                .min(Comparator.naturalOrder());

        Boolean breached = null;
        if (alert.getSlaDurationSeconds() != null && slaStartedAt.isPresent()) {
            Instant deadline = slaStartedAt.get().plusSeconds(alert.getSlaDurationSeconds());
            boolean terminal = List.of("RESOLVED", "CLOSED", "REJECTED", "DUPLICATE_MERGED").contains(alert.getStatus());
            breached = !terminal && Instant.now().isAfter(deadline);
        }

        return AlertDto.builder()
                .id(alert.getId())
                .title(alert.getTitle())
                .departmentName(alert.getDepartment() != null ? alert.getDepartment().getName() : null)
                .severity(alert.getSeverity())
                .tier(alert.getTier())
                .status(alert.getStatus())
                .assignedToName(alert.getAssignedUser() != null ? alert.getAssignedUser().getFullName() : null)
                .unassigned(unassigned)
                .receivedAt(alert.getReceivedAt())
                .slaDurationSeconds(alert.getSlaDurationSeconds())
                .slaStartedAt(slaStartedAt.orElse(null))
                .slaBreached(breached)
                .build();
    }
}
