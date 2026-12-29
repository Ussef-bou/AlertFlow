package com.alertflow.dashboardbff.dto;

import lombok.Builder;

import java.time.Instant;

@Builder
public record NotificationDto(
        String recipientName,
        String channel,
        String status,
        Instant createdAt,
        Instant sentAt
) {
}
