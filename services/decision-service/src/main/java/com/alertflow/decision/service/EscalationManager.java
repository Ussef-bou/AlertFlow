package com.alertflow.decision.service;

import com.alertflow.decision.model.AssignmentResult;
import com.alertflow.decision.model.DecisionEvaluation;
import com.alertflow.decision.model.EscalationResult;
import com.alertflow.decision.model.SLAResult;
import org.springframework.stereotype.Service;

@Service
public class EscalationManager {

    private final EscalationLevelResolver escalationLevelResolver;

    public EscalationManager(
            EscalationLevelResolver escalationLevelResolver
    ) {
        this.escalationLevelResolver =
                escalationLevelResolver;
    }

    public EscalationResult evaluate(
            DecisionEvaluation evaluation,
            AssignmentResult assignment,
            SLAResult sla
    ) {

        if (assignment.assigned()) {
            return EscalationResult.none();
        }

        int currentLevel =
                escalationLevelResolver.resolve(
                        evaluation.tier()
                );

        int nextLevel = currentLevel + 1;

        if (nextLevel > 5) {
            return EscalationResult.none();
        }

        return EscalationResult.escalate(
                nextLevel
        );
    }
}