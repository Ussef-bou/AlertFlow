package com.alertflow.simulateur.model;

import java.util.Map;

public record GeneratedAlert(
        String alertId,
        String sourceId,
        String department,
        String title,
        String description,
        Map<String, String> rawMetrics,
        String correlationId
) {
}