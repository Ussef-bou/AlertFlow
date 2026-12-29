package com.alertflow.enrichment.model;

public record EnrichmentResult(
        double businessCriticality,
        double sourceReliabilityScore,
        int historicalFrequency24h,
        int correlationCount,
        boolean isDuplicate,
        int duplicateCount,
        String metricsSeverity,
        double keywordScore
) {
}