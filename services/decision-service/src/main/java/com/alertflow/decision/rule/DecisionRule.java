package com.alertflow.decision.rule;

import com.alertflow.decision.model.DecisionContext;

public interface DecisionRule {

    int priority();

    boolean applies(DecisionContext context);

    RuleResult evaluate(DecisionContext context);
}