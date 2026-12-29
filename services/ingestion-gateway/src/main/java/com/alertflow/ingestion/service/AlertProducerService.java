package com.alertflow.ingestion.service;

import com.alertflow.ingestion.dto.AlertSubmissionDto;
import com.alertflow.ingestion.entity.AlertEntity;
import com.alertflow.ingestion.repository.AlertRepository;
import com.alertflow.ingestion.repository.DepartmentRepository;
import com.alertflow.ingestion.repository.SourceRepository;
import com.omninetworks.alerting.v1.Alert;
import com.omninetworks.alerting.v1.AlertStatus;
import com.omninetworks.alerting.v1.ConfidentialityLevel;
import com.omninetworks.alerting.v1.SourceInfo;
import com.omninetworks.alerting.v1.SourceType;
import com.google.protobuf.util.Timestamps;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collections;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertProducerService {

    private final KafkaTemplate<String, byte[]> kafkaTemplate;
    private final AlertRepository alertRepository;
    private final DepartmentRepository departmentRepository;
    private final SourceRepository sourceRepository;

    @Value("${kafka.topics.alerts.received}")
    private String rawAlertsTopic;

    public AlertResult sendAlertToKafka(AlertSubmissionDto submissionDto) {

        UUID alertId = parseOrGenerate(submissionDto.getAlertId());
        UUID correlationId = parseOrGenerate(submissionDto.getCorrelationId());

        UUID sourceId;
        try {
            sourceId = UUID.fromString(submissionDto.getSourceId());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("sourceId invalide : " + submissionDto.getSourceId());
        }

        String sourceTypeSnapshot = sourceRepository
                .findActiveTypeById(sourceId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Source inconnue ou inactive : " + sourceId));

        UUID departmentId = departmentRepository
                .findActiveIdByName(submissionDto.getDepartment())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Département inconnu ou inactif : " + submissionDto.getDepartment()));

        // --- 1. Persistance immédiate ---
        AlertEntity entity = new AlertEntity();
        entity.setId(alertId);
        entity.setCorrelationId(correlationId);
        entity.setSourceId(sourceId);
        entity.setSourceTypeSnapshot(sourceTypeSnapshot);
        entity.setDepartmentId(departmentId);
        entity.setConfidentialityLevel("INTERNAL");
        entity.setTitle(submissionDto.getTitle());
        entity.setDescription(submissionDto.getDescription());
        entity.setStatus("RECEIVED");
        entity.setReceivedAt(Instant.now());
        entity.setUpdatedAt(Instant.now());
        alertRepository.save(entity);

        // --- 2. Construction protobuf + envoi Kafka ---
        Alert alert = Alert.newBuilder()
                .setId(alertId.toString())
                .setCorrelationId(correlationId.toString())
                .setSource(
                        SourceInfo.newBuilder()
                                .setSourceId(sourceId.toString())
                                .setType(mapSourceType(sourceTypeSnapshot))
                                .build()
                )
                .setDepartment(submissionDto.getDepartment())
                .setConfidentialityLevel(ConfidentialityLevel.INTERNAL)
                .setTitle(submissionDto.getTitle())
                .setDescription(
                        submissionDto.getDescription() == null ? "" : submissionDto.getDescription())
                .setReceivedAt(Timestamps.fromMillis(System.currentTimeMillis()))
                .setStatus(AlertStatus.RECEIVED)
                .putAllRawMetrics(
                        submissionDto.getRawMetrics() == null
                                ? Collections.emptyMap()
                                : submissionDto.getRawMetrics())
                .build();

        kafkaTemplate.send(rawAlertsTopic, alertId.toString(), alert.toByteArray());

        log.info("Alerte {} publiée sur {} avec correlationId {}", alertId, rawAlertsTopic, correlationId);

        return AlertResult.builder()
                .alertId(alertId.toString())
                .correlationId(correlationId.toString())
                .build();
    }

    private SourceType mapSourceType(String type) {
        return switch (type) {
            case "MONITORING" -> SourceType.MONITORING;
            case "IOT" -> SourceType.IOT;
            case "API_EXTERNAL" -> SourceType.API_EXTERNAL;
            case "MANUAL" -> SourceType.MANUAL;
            case "SIMULATOR" -> SourceType.SIMULATOR;
            default -> SourceType.SOURCE_TYPE_UNSPECIFIED;
        };
    }

    private UUID parseOrGenerate(String value) {
        if (value == null || value.isBlank()) {
            return UUID.randomUUID();
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return UUID.randomUUID();
        }
    }

    @lombok.Builder
    @lombok.Data
    public static class AlertResult {
        private String alertId;
        private String correlationId;
    }
}