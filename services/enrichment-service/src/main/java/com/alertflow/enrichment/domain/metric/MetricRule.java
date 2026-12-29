package com.alertflow.enrichment.domain.metric;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public record MetricRule(
        UUID id,
        UUID departmentId,
        String metric,
        Operator operator,
        BigDecimal threshold,
        Severity severity,
        BigDecimal weight
) {

    public enum Operator {
        GT,
        LT,
        GTE,
        LTE,
        EQ
    }

    public enum Severity {
        INFO,
        MINOR,
        MAJOR,
        CRITICAL
    }

    public MetricRule {
        Objects.requireNonNull(departmentId);
        Objects.requireNonNull(metric);
        Objects.requireNonNull(operator);
        Objects.requireNonNull(threshold);
        Objects.requireNonNull(severity);
        Objects.requireNonNull(weight);

        if (weight.compareTo(BigDecimal.ZERO) < 0
                || weight.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException(
                    "Weight must be between 0 and 1"
            );
        }
    }

    public boolean matches(BigDecimal value) {

        Objects.requireNonNull(value);

        int comparison = value.compareTo(threshold);

        return switch (operator) {
            case GT -> comparison > 0;
            case LT -> comparison < 0;
            case GTE -> comparison >= 0;
            case LTE -> comparison <= 0;
            case EQ -> comparison == 0;
        };
    }
}