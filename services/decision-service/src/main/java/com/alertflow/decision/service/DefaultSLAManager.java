package com.alertflow.decision.service;

import com.alertflow.decision.entity.SlaTimer;
import com.alertflow.decision.exception.DecisionProcessingException;
import com.alertflow.decision.model.DecisionContext;
import com.alertflow.decision.model.DecisionEvaluation;
import com.alertflow.decision.model.SLAResult;
import com.alertflow.decision.repository.SlaTimerRepository;
import com.omninetworks.alerting.v1.Severity;
import org.springframework.stereotype.Service;

@Service
public class DefaultSLAManager implements SLAManager {

    private final SlaTimerRepository slaTimerRepository;

    public DefaultSLAManager(
            SlaTimerRepository slaTimerRepository
    ) {
        this.slaTimerRepository = slaTimerRepository;
    }

    @Override
    public SLAResult resolve(
            DecisionContext context,
            DecisionEvaluation evaluation
    ) {

        Severity severity = context.severity();

        SlaTimer timer =
                slaTimerRepository
                        .findByTierAndSeverity(
                                evaluation.tier(),
                                severity
                        )
                        .orElseThrow(() ->
                                new DecisionProcessingException(
                                        "No SLA timer found for tier="
                                                + evaluation.tier()
                                                + ", severity="
                                                + severity
                                )
                        );

        return new SLAResult(
                timer.getDurationSeconds()
        );
    }
}