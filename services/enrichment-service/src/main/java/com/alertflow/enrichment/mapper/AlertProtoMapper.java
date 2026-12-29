package com.alertflow.enrichment.mapper;

import com.alertflow.enrichment.model.EnrichmentResult;
import com.alertflow.enrichment.model.RawAlert;
import com.omninetworks.alerting.v1.Alert;
import com.omninetworks.alerting.v1.AlertStatus;
import com.omninetworks.alerting.v1.EnrichmentData;
import com.omninetworks.alerting.v1.SourceInfo;
import com.omninetworks.alerting.v1.SourceType;
import com.google.protobuf.util.Timestamps;

import java.time.Instant;

public final class AlertProtoMapper {

    private AlertProtoMapper() {}

    public static Alert toEnrichedAlert(
            RawAlert rawAlert,
            EnrichmentResult enrichment
    ) {

        // 1. Construire l'enrichissement
        EnrichmentData enrichmentData = EnrichmentData.newBuilder()
                .setBusinessCriticality(enrichment.businessCriticality())
                .setSourceReliabilityScore(enrichment.sourceReliabilityScore())
                .setHistoricalFrequency24H(enrichment.historicalFrequency24h())
                .setCorrelationCount(enrichment.correlationCount())
                .setIsDuplicate(enrichment.isDuplicate())
                .setDuplicateCount(enrichment.duplicateCount())
                .setMetricsSeverity(enrichment.metricsSeverity())
                .setKeywordScore(enrichment.keywordScore())
                .build();

        // 2. Construire l'Alert complète
        return Alert.newBuilder()
                .setId(rawAlert.alertId())
                .setCorrelationId(rawAlert.correlationId())
                .setSource(
                        SourceInfo.newBuilder()
                                .setSourceId(rawAlert.sourceId())
                                .setType(SourceType.SOURCE_TYPE_UNSPECIFIED)
                                .build()
                )
                .setDepartment(rawAlert.department())
                .setTitle(rawAlert.title())
                .setDescription(rawAlert.description())
                .setConfidentialityLevel(rawAlert.confidentialityLevel())
                .putAllMetadata(rawAlert.rawMetrics())
                .setReceivedAt(Timestamps.fromMillis(Instant.now().toEpochMilli()))
                .setEnrichment(enrichmentData)
                .setStatus(AlertStatus.ENRICHED)
                .build();
    }
}