package com.alertflow.enrichment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CorrelationService {

    private final HistoricalAlertDataProvider dataProvider;

    public int calculate(
            UUID departmentId,
            String correlationId
    ) {

        if (departmentId == null || correlationId == null) {
            return 0;
        }

        UUID correlationUuid;

        try {
            correlationUuid = UUID.fromString(correlationId);
        } catch (IllegalArgumentException e) {
            return 0;
        }

        return (int) dataProvider.countByDepartmentAndCorrelation(
                departmentId,
                correlationUuid
        );
    }
}