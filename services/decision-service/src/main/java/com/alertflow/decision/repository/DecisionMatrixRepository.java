package com.alertflow.decision.repository;

import com.alertflow.decision.model.DecisionMatrixRule;
import com.omninetworks.alerting.v1.CriticalityLevel;
import com.omninetworks.alerting.v1.Severity;

import java.util.Optional;

public interface DecisionMatrixRepository {

    Optional<DecisionMatrixRule> findByCombination(
            Severity severity,
            CriticalityLevel criticalityLevel,
            boolean correlated
    );
}