package com.alertflow.enrichment.model;

import com.omninetworks.alerting.v1.ConfidentialityLevel;
import java.util.Map;

public record RawAlert(
        String alertId,
        String correlationId,
        String sourceId,
        String department,
        String title,
        String description,
        Map<String, String> rawMetrics,
        ConfidentialityLevel confidentialityLevel
) { }