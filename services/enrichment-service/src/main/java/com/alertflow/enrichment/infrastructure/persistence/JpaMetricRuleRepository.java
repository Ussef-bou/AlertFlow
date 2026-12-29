package com.alertflow.enrichment.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaMetricRuleRepository
        extends JpaRepository<MetricRuleEntity, UUID> {

    List<MetricRuleEntity> findByDepartmentIdAndActiveTrue(
            UUID departmentId
    );

    Optional<MetricRuleEntity> findByDepartmentIdAndMetricAndActiveTrue(
            UUID departmentId,
            String metric
    );
}