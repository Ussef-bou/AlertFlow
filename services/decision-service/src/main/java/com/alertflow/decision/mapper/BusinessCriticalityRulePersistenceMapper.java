package com.alertflow.decision.mapper;

import com.alertflow.decision.model.BusinessCriticalityRule;
import com.alertflow.decision.entity.BusinessCriticalityRuleEntity;
import org.springframework.stereotype.Component;

@Component
public class BusinessCriticalityRulePersistenceMapper {

    public BusinessCriticalityRule toDomain(
            BusinessCriticalityRuleEntity entity
    ) {
        return new BusinessCriticalityRule(
                entity.getId(),
                entity.getDepartmentId(),
                entity.getCriticalityScore(),
                entity.isActive()
        );
    }
}