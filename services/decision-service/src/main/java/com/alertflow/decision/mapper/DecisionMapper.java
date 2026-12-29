package com.alertflow.decision.mapper;

import com.alertflow.decision.model.DecisionContext;
import com.omninetworks.alerting.v1.Alert;
import com.omninetworks.alerting.v1.ClassificationResult;
import com.omninetworks.alerting.v1.EnrichmentData;
import com.alertflow.decision.exception.DecisionProcessingException;
import org.springframework.stereotype.Component;
import com.omninetworks.alerting.v1.AlertStatus;
import com.omninetworks.alerting.v1.DecisionResult;
@Component
public class DecisionMapper {

    public DecisionContext toContext(Alert alert) {
        if (alert == null) {
            throw new DecisionProcessingException(
                    "Alert must not be null"
            );
        }

        if (alert.getId().isBlank()) {
            throw new DecisionProcessingException(
                    "Alert ID is required"
            );
        }

        if (!alert.hasClassification()) {
            throw new DecisionProcessingException(
                    "Classification is required for decision"
            );
        }

        if (!alert.hasEnrichment()) {
            throw new DecisionProcessingException(
                    "Enrichment is required for decision"
            );
        }
        ClassificationResult classification =
                alert.getClassification();

        EnrichmentData enrichment =
                alert.getEnrichment();

        return new DecisionContext(
                alert.getId(),
                alert.getCorrelationId(),
                alert.getDepartment(),

                classification.getSeverity(),
                classification.getConfidence(),

                enrichment.getBusinessCriticality(),
                enrichment.getSourceReliabilityScore(),

                enrichment.getHistoricalFrequency24H(),
                enrichment.getCorrelationCount(),

                enrichment.getIsDuplicate(),
                enrichment.getDuplicateCount(),

                enrichment.getMetricsSeverity(),
                enrichment.getKeywordScore()
        );
    }
    public Alert applyDecision(
            Alert alert,
            DecisionResult decision
    ) {

        return Alert.newBuilder(alert)
                .setDecision(decision)
                .setStatus(AlertStatus.ASSIGNED)
                .build();
    }
}