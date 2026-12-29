package com.alertflow.classification_service_java.service;

import com.alertflow.classification_service_java.grpc.MlGrpcClient;
import com.omninetworks.alerting.v1.Alert;
import com.omninetworks.alerting.v1.ClassifyRequest;
import com.omninetworks.alerting.v1.ClassifyResponse;
import org.springframework.stereotype.Service;

@Service
public class ClassificationOrchestrator {

    private final MlGrpcClient mlGrpcClient;

    public ClassificationOrchestrator(
            MlGrpcClient mlGrpcClient
    ) {
        this.mlGrpcClient = mlGrpcClient;
    }

    public ClassifyResponse classify(Alert alert) {

        var enrichment = alert.getEnrichment();

        ClassifyRequest request =
                ClassifyRequest.newBuilder()

                        .setAlertId(
                                alert.getId()
                        )

                        .setCorrelationId(
                                alert.getCorrelationId()
                        )

                        .setDepartment(
                                alert.getDepartment()
                        )

                        .setMetricsSeverity(
                                enrichment.getMetricsSeverity()
                        )

                        .setBusinessCriticality(
                                enrichment.getBusinessCriticality()
                        )

                        .setKeywordScore(
                                enrichment.getKeywordScore()
                        )

                        .setHistoricalFrequency24H(
                                enrichment.getHistoricalFrequency24H()
                        )

                        .setCorrelationCount(
                                enrichment.getCorrelationCount()
                        )

                        .setDuplicateCount(
                                enrichment.getDuplicateCount()
                        )

                        .setSourceReliabilityScore(
                                enrichment.getSourceReliabilityScore()
                        )

                        .build();

        return mlGrpcClient.classify(request);
    }
}