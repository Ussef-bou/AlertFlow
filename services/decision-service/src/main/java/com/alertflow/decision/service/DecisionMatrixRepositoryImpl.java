package com.alertflow.decision.service;

import com.alertflow.decision.model.DecisionMatrixRule;
import com.alertflow.decision.mapper.DecisionMatrixPersistenceMapper;
import com.alertflow.decision.repository.JpaDecisionMatrixRepository;
import com.alertflow.decision.repository.DecisionMatrixRepository;
import com.omninetworks.alerting.v1.CriticalityLevel;
import com.omninetworks.alerting.v1.Severity;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DecisionMatrixRepositoryImpl
        implements DecisionMatrixRepository {

    private final JpaDecisionMatrixRepository jpaRepository;
    private final DecisionMatrixPersistenceMapper mapper;

    public DecisionMatrixRepositoryImpl(
            JpaDecisionMatrixRepository jpaRepository,
            DecisionMatrixPersistenceMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<DecisionMatrixRule> findByCombination(
            Severity severity,
            CriticalityLevel criticalityLevel,
            boolean correlated
    ) {
        return jpaRepository
                .findBySeverityAndCriticalityLevelAndCorrelated(
                        severity.name(),
                        criticalityLevel.name(),
                        correlated
                )
                .map(mapper::toDomain);
    }
}