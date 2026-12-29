package com.alertflow.enrichment.service;

import com.alertflow.enrichment.repository.AlertHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HistoricalAlertDataProviderImplTest {

    @Mock
    private AlertHistoryRepository repository;

    @InjectMocks
    private HistoricalAlertDataProviderImpl provider;

    @Test
    void shouldCountSimilarAlerts() {
        UUID deptId = UUID.randomUUID();
        // On utilise any() simple
        when(repository.countByDepartmentIdAndReceivedAtAfter(eq(deptId), any()))
                .thenReturn(42L);

        long result = provider.countSimilarAlerts(deptId, Duration.ofHours(24));

        assertEquals(42L, result);
    }

    @Test
    void shouldCountDuplicates() {
        UUID sourceId = UUID.randomUUID();
        when(repository.countBySourceIdAndTitleAndDescription(sourceId, "Test", "Desc"))
                .thenReturn(3L);

        long result = provider.countDuplicates(sourceId, "Test", "Desc");

        assertEquals(3L, result);
    }
}