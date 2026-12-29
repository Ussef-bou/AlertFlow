package com.alertflow.dashboardbff.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
public record AlertDetailsDto(
        UUID id,
        String title,
        String description,
        String departmentName,
        String sourceName,
        String status,
        Instant receivedAt,
        ClassificationDetailsDto classification,
        DecisionDetailsDto decision,
        SlaDto sla,
        List<AssignmentDto> assignments,
        List<NotificationDto> notifications,
        List<TimelineEventDto> timeline
) {
}
