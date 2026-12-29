package com.alertflow.decision.repository;

import com.alertflow.decision.entity.BusinessCriticalityRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaBusinessCriticalityRuleRepository
        extends JpaRepository<BusinessCriticalityRuleEntity, UUID> {

    Optional<BusinessCriticalityRuleEntity>
    findByDepartmentIdAndActiveTrue(UUID departmentId);
}