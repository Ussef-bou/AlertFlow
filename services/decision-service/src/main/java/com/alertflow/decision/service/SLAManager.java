package com.alertflow.decision.service;

import com.alertflow.decision.model.DecisionContext;
import com.alertflow.decision.model.DecisionEvaluation;
import com.alertflow.decision.model.SLAResult;

public interface SLAManager {

    SLAResult resolve(
            DecisionContext context,
            DecisionEvaluation evaluation
    );
}