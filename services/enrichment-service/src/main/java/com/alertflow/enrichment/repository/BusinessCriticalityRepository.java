package com.alertflow.enrichment.repository;

import com.alertflow.enrichment.domain.business.BusinessCriticalityRule;

import java.util.Optional;
import java.util.UUID;

public interface BusinessCriticalityRepository {

    Optional<BusinessCriticalityRule> findByDepartmentId(UUID departmentId);
}