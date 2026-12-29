package com.alertflow.decision.repository;

import com.alertflow.decision.entity.DecisionMatrixRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaDecisionMatrixRepository
        extends JpaRepository<DecisionMatrixRuleEntity, UUID> {

    Optional<DecisionMatrixRuleEntity>
    findBySeverityAndCriticalityLevelAndCorrelated(
            String severity,
            String criticalityLevel,
            boolean correlated
    );
}