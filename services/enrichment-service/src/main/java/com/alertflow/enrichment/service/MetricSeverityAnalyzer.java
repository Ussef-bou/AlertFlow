package com.alertflow.enrichment.service;

import java.util.Map;
import java.util.UUID;

public interface MetricSeverityAnalyzer {

    record MetricAnalysisResult(String severity, double weight) {}

    MetricAnalysisResult analyze(Map<String, String> rawMetrics, UUID departmentId);
}