package com.alertflow.classification_service_java.service;

import com.alertflow.classification_service_java.entity.AlertEntity;
import com.alertflow.classification_service_java.entity.ClassificationResultEntity;
import com.alertflow.classification_service_java.repository.AlertRepository;
import com.alertflow.classification_service_java.repository.ClassificationResultRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.omninetworks.alerting.v1.Alert;
import com.omninetworks.alerting.v1.ClassifyResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;
@Service
@RequiredArgsConstructor
@Slf4j
public class ClassificationPersistenceService {

    private final AlertRepository alertRepository;
    private final ClassificationResultRepository resultRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void persist(Alert alert, ClassifyResponse response) {
        UUID alertId = UUID.fromString(alert.getId());

        AlertEntity entity = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalStateException(
                        "Alerte introuvable en base pour classification : " + alertId));

        entity.setSeverity(response.getSeverity().name());
        entity.setConfidence(response.getConfidence());
        entity.setModelVersion(response.getModelVersion());
        entity.setUsedFallback(response.getUsedFallback());
        entity.setStatus("CLASSIFIED");
        entity.setUpdatedAt(Instant.now());
        alertRepository.save(entity);

        ClassificationResultEntity result = new ClassificationResultEntity();
        result.setAlertId(alertId);
        result.setSeverity(response.getSeverity().name());
        result.setConfidence(response.getConfidence());
        result.setModelVersion(response.getModelVersion());
        result.setUsedFallback(response.getUsedFallback());
        result.setTopFeaturesJson(toJson(response.getTopFeaturesList()));
        result.setCreatedAt(Instant.now());
        resultRepository.save(result);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return "[]";
        }
    }
}