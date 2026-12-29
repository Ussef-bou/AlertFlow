package com.alertflow.classification_service_java.mapper;

import com.google.protobuf.util.Timestamps;
import com.omninetworks.alerting.v1.Alert;
import com.omninetworks.alerting.v1.AlertStatus;
import com.omninetworks.alerting.v1.ClassificationResult;
import com.omninetworks.alerting.v1.ClassifyResponse;
import org.springframework.stereotype.Component;

@Component
public class ClassificationMapper {

    public Alert toClassifiedAlert(
            Alert alert,
            ClassifyResponse result
    ) {

        ClassificationResult classification =
                ClassificationResult.newBuilder()

                        .setSeverity(
                                result.getSeverity()
                        )

                        .setConfidence(
                                result.getConfidence()
                        )

                        .setModelVersion(
                                result.getModelVersion()
                        )

                        .setUsedFallback(
                                result.getUsedFallback()
                        )

                        .addAllTopFeatures(
                                result.getTopFeaturesList()
                        )

                        .build();

        return alert.toBuilder()

                .setClassification(
                        classification
                )

                .setStatus(
                        AlertStatus.CLASSIFIED
                )

                .build();
    }
}