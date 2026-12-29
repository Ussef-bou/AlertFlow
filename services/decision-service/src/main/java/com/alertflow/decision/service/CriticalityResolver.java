package com.alertflow.decision.service;

import com.alertflow.decision.exception.DecisionProcessingException;
import com.alertflow.decision.model.BusinessCriticalityRule;
import com.alertflow.decision.repository.BusinessCriticalityRuleRepository;
import com.alertflow.decision.repository.CriticalityBandRepository;
import com.omninetworks.alerting.v1.CriticalityLevel;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CriticalityResolver {

    private final DepartmentResolver departmentResolver;
    private final BusinessCriticalityRuleRepository
            businessCriticalityRuleRepository;
    private final CriticalityBandRepository
            criticalityBandRepository;

    public CriticalityResolver(
            DepartmentResolver departmentResolver,
            BusinessCriticalityRuleRepository
                    businessCriticalityRuleRepository,
            CriticalityBandRepository
                    criticalityBandRepository
    ) {
        this.departmentResolver = departmentResolver;
        this.businessCriticalityRuleRepository =
                businessCriticalityRuleRepository;
        this.criticalityBandRepository =
                criticalityBandRepository;
    }

    public CriticalityLevel resolve(
            String departmentName
    ) {
        UUID departmentId =
                departmentResolver.resolve(departmentName);

        BusinessCriticalityRule rule =
                businessCriticalityRuleRepository
                        .findActiveByDepartmentId(departmentId)
                        .orElseThrow(() ->
                                new DecisionProcessingException(
                                        "No active business criticality "
                                                + "rule found for department "
                                                + departmentName
                                )
                        );

        return criticalityBandRepository
                .findByScore(rule.criticalityScore())
                .orElseThrow(() ->
                        new DecisionProcessingException(
                                "No criticality band found for score "
                                        + rule.criticalityScore()
                        )
                )
                .level();
    }
}