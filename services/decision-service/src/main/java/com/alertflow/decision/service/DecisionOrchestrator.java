package com.alertflow.decision.service;

import com.alertflow.decision.entity.AlertAssignmentEntity;
import com.alertflow.decision.entity.AlertEntity;
import com.alertflow.decision.mapper.DecisionMapper;
import com.alertflow.decision.model.AssignmentResult;
import com.alertflow.decision.model.DecisionContext;
import com.alertflow.decision.model.DecisionEvaluation;
import com.alertflow.decision.model.SLAResult;
import com.alertflow.decision.repository.AlertAssignmentRepository;
import com.alertflow.decision.repository.AlertRepository;
import com.omninetworks.alerting.v1.Alert;
import com.omninetworks.alerting.v1.AlertStatus;
import com.omninetworks.alerting.v1.DecisionResult;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class DecisionOrchestrator {

    private final DecisionMapper decisionMapper;
    private final RuleEvaluator ruleEvaluator;
    private final AssignmentManager assignmentManager;
    private final SLAManager slaManager;
    private final AlertRepository alertRepository;
    private final AlertAssignmentRepository alertAssignmentRepository;

    public DecisionOrchestrator(
            DecisionMapper decisionMapper,
            RuleEvaluator ruleEvaluator,
            AssignmentManager assignmentManager,
            SLAManager slaManager,
            AlertRepository alertRepository,
            AlertAssignmentRepository alertAssignmentRepository
    ) {
        this.decisionMapper = decisionMapper;
        this.ruleEvaluator = ruleEvaluator;
        this.assignmentManager = assignmentManager;
        this.slaManager = slaManager;
        this.alertRepository = alertRepository;
        this.alertAssignmentRepository = alertAssignmentRepository;
    }

    public Alert process(Alert alert) {

        // 1. Construire le contexte métier
        DecisionContext context =
                decisionMapper.toContext(alert);

        // 2. Évaluer les règles de décision
        DecisionEvaluation evaluation =
                ruleEvaluator.evaluate(context);

        // 3. Déterminer le destinataire initial
        AssignmentResult assignment =
                assignmentManager.assign(context, evaluation);

        // 4. Calculer le SLA (durée de réponse attendue)
        SLAResult sla =
                slaManager.resolve(context, evaluation);

        // 5. Persister la décision + le SLA dans `alerts`
        UUID alertUuid = UUID.fromString(alert.getId());

        AlertEntity entity = alertRepository.findById(alertUuid)
                .orElseThrow(() -> new IllegalStateException(
                        "Alerte introuvable en base pour décision : " + alertUuid));

        entity.setTier(evaluation.tier().name());
        entity.setCriticalityLevelApplied(evaluation.criticalityLevelApplied().name());
        entity.setCorrelatedApplied(evaluation.correlatedApplied());
        entity.setAssignedUserId(
                assignment.assigned() ? UUID.fromString(assignment.assignedUserId()) : null);
        entity.setEscalationLevel(evaluation.escalationLevel());
        entity.setSlaDurationSeconds(sla.responseTimeSeconds());
        entity.setStatus(assignment.assigned() ? "ASSIGNED" : "CLASSIFIED");
        entity.setUpdatedAt(Instant.now());
        alertRepository.save(entity);

        // 6. Tracer la tentative d'assignation
        AlertAssignmentEntity assignmentLog = new AlertAssignmentEntity();
        assignmentLog.setAlertId(alertUuid);
        assignmentLog.setAssignedUserId(
                assignment.assigned() ? UUID.fromString(assignment.assignedUserId()) : null);
        assignmentLog.setEscalationLevel(evaluation.escalationLevel());
        assignmentLog.setOutcome(assignment.assigned() ? "NOTIFIED" : "SKIPPED_UNAVAILABLE");
        assignmentLog.setAssignedAt(Instant.now());
        alertAssignmentRepository.save(assignmentLog);

        // 7. Construire le résultat de décision (protobuf, sans le SLA)
        DecisionResult decision =
                buildDecisionResult(evaluation, assignment);

        // 8. Déterminer le nouveau statut
        AlertStatus status =
                assignment.assigned()
                        ? AlertStatus.ASSIGNED
                        : AlertStatus.CLASSIFIED;

        // 9. Retourner l'alerte enrichie
        return alert.toBuilder()
                .setDecision(decision)
                .setStatus(status)
                .build();
    }

    private DecisionResult buildDecisionResult(
            DecisionEvaluation evaluation,
            AssignmentResult assignment
    ) {

        DecisionResult.Builder builder =
                DecisionResult.newBuilder()
                        .setTier(evaluation.tier())
                        .setCriticalityLevelApplied(evaluation.criticalityLevelApplied())
                        .setCorrelatedApplied(evaluation.correlatedApplied())
                        .setEscalationLevel(evaluation.escalationLevel());

        if (assignment.assigned() && assignment.assignedUserId() != null) {
            builder.setAssignedUserId(assignment.assignedUserId());
        }

        return builder.build();
    }
}