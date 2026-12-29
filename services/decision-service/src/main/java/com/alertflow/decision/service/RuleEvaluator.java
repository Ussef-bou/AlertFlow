package com.alertflow.decision.service;

import com.alertflow.decision.model.DecisionContext;
import com.alertflow.decision.model.DecisionEvaluation;
import org.springframework.stereotype.Service;

@Service
public class RuleEvaluator {

    private final CriticalityResolver criticalityResolver;
    private final DecisionMatrixService decisionMatrixService;

    public RuleEvaluator(
            CriticalityResolver criticalityResolver,
            DecisionMatrixService decisionMatrixService
    ) {
        this.criticalityResolver = criticalityResolver;
        this.decisionMatrixService = decisionMatrixService;
    }

    public DecisionEvaluation evaluate(
            DecisionContext context
    ) {

        var criticalityLevel =
                criticalityResolver.resolve(
                        context.department()
                );

        return decisionMatrixService.evaluate(
                context,
                criticalityLevel
        );
    }
}