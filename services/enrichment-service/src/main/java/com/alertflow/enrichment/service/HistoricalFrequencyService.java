package com.alertflow.enrichment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HistoricalFrequencyService {

    private static final Duration WINDOW = Duration.ofHours(24);

    private final HistoricalAlertDataProvider dataProvider;

    public int calculate(UUID departmentId) {
        long count = dataProvider.countSimilarAlerts(departmentId, WINDOW);
        return Math.toIntExact(count);
    }
}