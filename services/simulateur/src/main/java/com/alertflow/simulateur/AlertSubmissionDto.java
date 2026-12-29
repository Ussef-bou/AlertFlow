package com.alertflow.simulateur;

import java.util.Map;

public record AlertSubmissionDto(
        String sourceId,
        String department,
        String title,
        String description,
        Map<String, String> rawMetrics,
        String alertId,
        String correlationId
) {
}