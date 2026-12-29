package com.alertflow.enrichment.infrastructure.persistence;

import com.alertflow.enrichment.domain.metric.MetricRule;
import com.alertflow.enrichment.repository.MetricRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class MetricRuleRepositoryAdapter
        implements MetricRuleRepository {

    private final JpaMetricRuleRepository jpaRepository;

    @Override
    public List<MetricRule> findByDepartmentAndActive(
            UUID departmentId
    ) {
        return jpaRepository
                .findByDepartmentIdAndActiveTrue(departmentId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<MetricRule> findByDepartmentAndMetric(
            UUID departmentId,
            String metric
    ) {
        return jpaRepository
                .findByDepartmentIdAndMetricAndActiveTrue(
                        departmentId,
                        metric
                )
                .map(this::toDomain);
    }

    private MetricRule toDomain(
            MetricRuleEntity entity
    ) {
        return new MetricRule(
                entity.getId(),
                entity.getDepartmentId(),
                entity.getMetric(),
                mapOperator(entity.getOperator()),
                entity.getThreshold(),
                MetricRule.Severity.valueOf(
                        entity.getSeverity()
                ),
                entity.getWeight()
        );
    }

    private MetricRule.Operator mapOperator(
            String operator
    ) {
        return switch (operator) {
            case ">" -> MetricRule.Operator.GT;
            case "<" -> MetricRule.Operator.LT;
            case ">=" -> MetricRule.Operator.GTE;
            case "<=" -> MetricRule.Operator.LTE;
            case "==" -> MetricRule.Operator.EQ;
            default -> throw new IllegalArgumentException(
                    "Unsupported metric operator: " + operator
            );
        };
    }
}