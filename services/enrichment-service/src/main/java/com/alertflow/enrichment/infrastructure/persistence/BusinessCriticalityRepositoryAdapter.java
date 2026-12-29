package com.alertflow.enrichment.infrastructure.persistence;

import com.alertflow.enrichment.domain.business.BusinessCriticalityRule;
import com.alertflow.enrichment.repository.BusinessCriticalityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import com.alertflow.enrichment.entity.BusinessCriticalityRuleEntity;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class BusinessCriticalityRepositoryAdapter
        implements BusinessCriticalityRepository {

    private final JpaBusinessCriticalityRepository jpaRepository;

    @Override
    public Optional<BusinessCriticalityRule> findByDepartmentId(
            UUID departmentId
    ) {
        return jpaRepository
                .findByDepartmentIdAndActiveTrue(departmentId)
                .map(this::toDomain);
    }

    private BusinessCriticalityRule toDomain(
                BusinessCriticalityRuleEntity entity
    ) {
        return new BusinessCriticalityRule(
                entity.getId(),
                entity.getDepartmentId(),
                entity.getCriticalityScore().doubleValue(),
                entity.isActive()
        );
    }
}