package com.alertflow.enrichment.service;

import com.alertflow.enrichment.domain.metric.MetricRule;
import com.alertflow.enrichment.repository.MetricRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MetricSeverityAnalyzerImpl
        implements MetricSeverityAnalyzer {

    private final MetricRuleRepository metricRuleRepository;

    @Override
    public MetricAnalysisResult analyze(
            Map<String, String> rawMetrics,
            UUID departmentId
    ) {

        if (rawMetrics == null || rawMetrics.isEmpty()) {
            return new MetricAnalysisResult("INFO", 0.0);
        }

        List<MetricRule> rules =
                metricRuleRepository.findByDepartmentAndActive(
                        departmentId
                );

        MetricRule bestMatch = null;

        for (MetricRule rule : rules) {

            String rawValue = rawMetrics.get(rule.metric());

            if (rawValue == null) {
                continue;
            }

            BigDecimal value;

            try {
                value = new BigDecimal(rawValue);
            } catch (NumberFormatException e) {
                continue;
            }

            if (!rule.matches(value)) {
                continue;
            }

            if (bestMatch == null
                    || compareSeverity(
                    rule.severity(),
                    bestMatch.severity()
            ) > 0) {

                bestMatch = rule;
            }
        }

        if (bestMatch == null) {
            return new MetricAnalysisResult("INFO", 0.0);
        }

        return new MetricAnalysisResult(
                bestMatch.severity().name(),
                bestMatch.weight().doubleValue()
        );
    }

    private int compareSeverity(
            MetricRule.Severity first,
            MetricRule.Severity second
    ) {

        return Integer.compare(
                severityRank(first),
                severityRank(second)
        );
    }

    private int severityRank(MetricRule.Severity severity) {

        return switch (severity) {
            case INFO -> 0;
            case MINOR -> 1;
            case MAJOR -> 2;
            case CRITICAL -> 3;
        };
    }
}