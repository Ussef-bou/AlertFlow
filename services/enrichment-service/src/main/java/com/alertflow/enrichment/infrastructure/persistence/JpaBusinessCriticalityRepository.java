package com.alertflow.enrichment.infrastructure.persistence;

import com.alertflow.enrichment.entity.BusinessCriticalityRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaBusinessCriticalityRepository
        extends JpaRepository<BusinessCriticalityRuleEntity, UUID> {

    Optional<BusinessCriticalityRuleEntity>
    findByDepartmentIdAndActiveTrue(UUID departmentId);
}