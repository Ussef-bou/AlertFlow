package com.alertflow.enrichment.service;

import java.time.Duration;
import java.util.UUID;

public interface HistoricalAlertDataProvider {

    long countSimilarAlerts(
            UUID departmentId,
            Duration window
    );

    long countByDepartmentAndCorrelation(
            UUID departmentId,
            UUID correlationId
    );

    long countDuplicates(
            UUID sourceId,
            String title,
            String description
    );
}