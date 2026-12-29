package com.alertflow.decision.service;

import com.alertflow.decision.exception.DecisionProcessingException;
import com.alertflow.decision.model.DecisionContext;
import com.alertflow.decision.model.DecisionEvaluation;
import com.alertflow.decision.model.DecisionMatrixRule;
import com.alertflow.decision.repository.DecisionMatrixRepository;
import com.omninetworks.alerting.v1.CriticalityLevel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DecisionMatrixService {

    private final DecisionMatrixRepository repository;

    public DecisionMatrixService(
            DecisionMatrixRepository repository
    ) {
        this.repository = repository;
    }

    public DecisionEvaluation evaluate(
            DecisionContext context,
            CriticalityLevel criticalityLevel
    ) {

        boolean correlated =
                context.correlationCount() > 0;

        log.info("Searching decision matrix rule: severity={}, criticality={}, correlated={}",
                context.severity(), criticalityLevel, correlated);

        DecisionMatrixRule rule =
                repository.findByCombination(
                        context.severity(),
                        criticalityLevel,
                        correlated
                ).orElseThrow(() -> {
                    log.error("No decision matrix rule found for severity={}, criticality={}, correlated={}",
                            context.severity(), criticalityLevel, correlated);
                    return new DecisionProcessingException(
                            "No decision matrix rule found for "
                                    + "severity="
                                    + context.severity()
                                    + ", criticality="
                                    + criticalityLevel
                                    + ", correlated="
                                    + correlated
                    );
                });

        log.info("Decision matrix rule found: tier={}", rule.tier());

        return new DecisionEvaluation(
                rule.tier(),
                rule.criticalityLevel(),
                rule.correlated(),
                1
        );
    }
}