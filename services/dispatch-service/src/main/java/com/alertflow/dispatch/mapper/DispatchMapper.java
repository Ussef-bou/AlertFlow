package com.alertflow.dispatch.mapper;

import com.alertflow.dispatch.exception.DispatchProcessingException;
import com.alertflow.dispatch.model.DispatchContext;
import com.omninetworks.alerting.v1.Alert;
import com.omninetworks.alerting.v1.ClassificationResult;
import com.omninetworks.alerting.v1.ConfidentialityLevel;
import com.omninetworks.alerting.v1.DecisionResult;
import com.omninetworks.alerting.v1.Severity;
import com.omninetworks.alerting.v1.Tier;
import org.springframework.stereotype.Component;

@Component
public class DispatchMapper {

    public DispatchContext toContext(Alert alert) {

        validate(alert);

        ClassificationResult classification =
                alert.getClassification();

        DecisionResult decision =
                alert.getDecision();

        return new DispatchContext(
                alert.getId(),
                alert.getCorrelationId(),
                alert.getDepartment(),
                alert.getTitle(),
                alert.getDescription(),
                extractSeverity(classification),
                classification.getConfidence(),
                extractConfidentiality(alert),
                extractTier(decision),
                decision.getAssignedUserId(),
                decision.getEscalationLevel()
        );
    }

    private Severity extractSeverity(
            ClassificationResult classification
    ) {

        Severity severity =
                classification.getSeverity();

        if (severity ==
                Severity.SEVERITY_UNSPECIFIED) {

            throw new DispatchProcessingException(
                    "Classification severity is unspecified"
            );
        }

        return severity;
    }

    private ConfidentialityLevel extractConfidentiality(
            Alert alert
    ) {

        ConfidentialityLevel level =
                alert.getConfidentialityLevel();

        if (level ==
                ConfidentialityLevel.CONFIDENTIALITY_UNSPECIFIED) {

            throw new DispatchProcessingException(
                    "Confidentiality level is unspecified: "
                            + alert.getId()
            );
        }

        return level;
    }

    private Tier extractTier(
            DecisionResult decision
    ) {

        Tier tier = decision.getTier();

        if (tier == Tier.TIER_UNSPECIFIED) {
            throw new DispatchProcessingException(
                    "Decision tier is unspecified"
            );
        }

        return tier;
    }

    private void validate(Alert alert) {

        if (alert == null) {
            throw new DispatchProcessingException(
                    "Alert must not be null"
            );
        }

        if (alert.getId().isBlank()) {
            throw new DispatchProcessingException(
                    "Alert id must not be blank"
            );
        }

        if (!alert.hasClassification()) {
            throw new DispatchProcessingException(
                    "Alert classification is missing: "
                            + alert.getId()
            );
        }

        if (!alert.hasDecision()) {
            throw new DispatchProcessingException(
                    "Alert decision is missing: "
                            + alert.getId()
            );
        }

        if (alert.getDecision()
                .getAssignedUserId()
                .isBlank()) {

            throw new DispatchProcessingException(
                    "Assigned user is missing: "
                            + alert.getId()
            );
        }
    }
}