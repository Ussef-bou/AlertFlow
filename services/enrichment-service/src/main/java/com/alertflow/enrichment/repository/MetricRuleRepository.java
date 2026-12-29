package com.alertflow.enrichment.repository;

import com.alertflow.enrichment.domain.metric.MetricRule;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MetricRuleRepository {

    List<MetricRule> findByDepartmentAndActive(
            UUID departmentId
    );

    Optional<MetricRule> findByDepartmentAndMetric(
            UUID departmentId,
            String metric
    );
}