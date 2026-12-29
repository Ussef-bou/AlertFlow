package com.alertflow.classification_service_java.service;

import com.omninetworks.alerting.v1.Alert;
import com.omninetworks.alerting.v1.ClassificationResult;
import com.omninetworks.alerting.v1.ClassifyResponse;

import org.springframework.stereotype.Component;

@Component
public class ClassificationResultMapper {

    public Alert apply(
            Alert alert,
            ClassifyResponse response
    ) {

        ClassificationResult.Builder classification =
                ClassificationResult.newBuilder()
                        .setSeverity(response.getSeverity())
                        .setConfidence(response.getConfidence())
                        .setModelVersion(response.getModelVersion())
                        .setUsedFallback(response.getUsedFallback());

        classification.addAllTopFeatures(
                response.getTopFeaturesList()
        );

        return alert.toBuilder()
                .setClassification(classification.build())
                .setStatus(
                        com.omninetworks.alerting.v1.AlertStatus.CLASSIFIED
                )
                .build();
    }
}