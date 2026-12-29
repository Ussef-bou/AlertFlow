package com.alertflow.enrichment.service;

import com.alertflow.enrichment.domain.metric.MetricRule;
import com.alertflow.enrichment.repository.MetricRuleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MetricSeverityAnalyzerImplTest {

    @Mock
    private MetricRuleRepository metricRuleRepository;

    @InjectMocks
    private MetricSeverityAnalyzerImpl analyzer;

    @Test
    void shouldReturnCriticalWhenCpuIsAbove95() {
        UUID deptId = UUID.randomUUID();
        Map<String, String> metrics = Map.of("cpu_usage", "98");
        
        MetricRule criticalRule = new MetricRule(
                UUID.randomUUID(), deptId, "cpu_usage",
                MetricRule.Operator.GT, new BigDecimal("95"),
                MetricRule.Severity.CRITICAL, new BigDecimal("1.0")
        );
        
        when(metricRuleRepository.findByDepartmentAndActive(deptId))
                .thenReturn(List.of(criticalRule));

        MetricSeverityAnalyzer.MetricAnalysisResult result = analyzer.analyze(metrics, deptId);

        assertEquals("CRITICAL", result.severity());
        assertEquals(1.0, result.weight());
    }
}