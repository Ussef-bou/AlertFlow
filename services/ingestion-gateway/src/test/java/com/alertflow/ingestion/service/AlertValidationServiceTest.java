package com.alertflow.ingestion.service;

import com.alertflow.ingestion.dto.AlertSubmissionDto;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AlertValidationServiceTest {

    private final AlertValidationService validationService = new AlertValidationService();

    @Test
    void shouldThrowExceptionWhenSourceSendsSeverity() {
        AlertSubmissionDto dto = AlertSubmissionDto.builder()
                .sourceId("src-1")
                .rawMetrics(Map.of("severity", "CRITICAL")) // INTERDIT !
                .build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validationService.validateNoClassificationFields(dto)
        );
        assertTrue(exception.getMessage().contains("sévérité"));
    }

    @Test
    void shouldPassWhenNoClassificationFields() {
        AlertSubmissionDto dto = AlertSubmissionDto.builder()
                .sourceId("src-1")
                .rawMetrics(Map.of("cpu_usage", "95"))
                .build();

        assertDoesNotThrow(() -> validationService.validateNoClassificationFields(dto));
    }
}