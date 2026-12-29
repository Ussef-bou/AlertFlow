package com.alertflow.decision.service;

import com.alertflow.decision.mapper.BusinessCriticalityRulePersistenceMapper;
import com.alertflow.decision.model.BusinessCriticalityRule;
import com.alertflow.decision.repository.BusinessCriticalityRuleRepository;
import com.alertflow.decision.repository.JpaBusinessCriticalityRuleRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class BusinessCriticalityRuleRepositoryImpl
        implements BusinessCriticalityRuleRepository {

    private final JpaBusinessCriticalityRuleRepository jpaRepository;
    private final BusinessCriticalityRulePersistenceMapper mapper;

    public BusinessCriticalityRuleRepositoryImpl(
            JpaBusinessCriticalityRuleRepository jpaRepository,
            BusinessCriticalityRulePersistenceMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<BusinessCriticalityRule> findActiveByDepartmentId(
            UUID departmentId
    ) {
        return jpaRepository
                .findByDepartmentIdAndActiveTrue(departmentId)
                .map(mapper::toDomain);
    }
}