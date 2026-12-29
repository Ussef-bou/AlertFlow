package com.alertflow.enrichment.service;

import com.alertflow.enrichment.repository.AlertHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class HistoricalAlertDataProviderImpl
        implements HistoricalAlertDataProvider {

    private final AlertHistoryRepository repository;

    @Override
    public long countSimilarAlerts(
            UUID departmentId,
            Duration window
    ) {

        Instant since = Instant.now().minus(window);

        return repository.countByDepartmentIdAndReceivedAtAfter(
                departmentId,
                since
        );
    }

    @Override
    public long countByDepartmentAndCorrelation(
            UUID departmentId,
            UUID correlationId
    ) {

        if (departmentId == null || correlationId == null) {
            return 0;
        }

        return repository.countByDepartmentIdAndCorrelationId(
                departmentId,
                correlationId
        );
    }

    @Override
    public long countDuplicates(
            UUID sourceId,
            String title,
            String description
    ) {

        if (sourceId == null) {
            return 0;
        }

        return repository.countBySourceIdAndTitleAndDescription(
                sourceId,
                title,
                description
        );
    }
}