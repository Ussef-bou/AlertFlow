package com.alertflow.decision.repository;

import com.alertflow.decision.model.BusinessCriticalityRule;

import java.util.Optional;
import java.util.UUID;

public interface BusinessCriticalityRuleRepository {

    Optional<BusinessCriticalityRule> findActiveByDepartmentId(
            UUID departmentId
    );
}