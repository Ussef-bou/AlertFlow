package com.alertflow.ingestion.service;

import com.alertflow.ingestion.dto.AlertSubmissionDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AlertValidationService {


    public void validateNoClassificationFields(AlertSubmissionDto submission) {

        if (submission.getRawMetrics() != null && submission.getRawMetrics().containsKey("severity")) {
            log.warn("Tentative de contournement : source {} a envoyé une sévérité !", submission.getSourceId());
            throw new IllegalArgumentException("Vous ne pouvez pas spécifier la sévérité. C'est calculé par le système.");
        }
        log.info("Validation passée pour la source {}", submission.getSourceId());
    }


    public void validateSource(String sourceId) {

        if (sourceId == null || sourceId.isEmpty()) {
            throw new IllegalArgumentException("Source inconnue");
        }
    }
}