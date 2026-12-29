package com.alertflow.decision.service;

import com.alertflow.decision.mapper.DecisionMapper;
import com.alertflow.decision.model.*;
import com.alertflow.decision.repository.AlertAssignmentRepository;
import com.alertflow.decision.repository.AlertRepository;
import com.omninetworks.alerting.v1.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.mock;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DecisionOrchestratorTest {

    @Mock private DecisionMapper decisionMapper;
    @Mock private RuleEvaluator ruleEvaluator;
    @Mock private AssignmentManager assignmentManager;
    @Mock private SLAManager slaManager;
    @Mock private AlertRepository alertRepository;
    @Mock private AlertAssignmentRepository alertAssignmentRepository;

    @InjectMocks
    private DecisionOrchestrator orchestrator;

    @Test
    void shouldProcessAlertAndAssignUser() {
        // ARRANGE
        String alertId = UUID.randomUUID().toString();
        Alert alert = Alert.newBuilder().setId(alertId).setCorrelationId("corr-1").build();
        
        DecisionContext context = mock(DecisionContext.class);
        DecisionEvaluation evaluation = new DecisionEvaluation(Tier.TIER_2_STANDARD, CriticalityLevel.MEDIUM, false, 1);
        AssignmentResult assignment = AssignmentResult.assigned(UUID.randomUUID().toString());
        SLAResult sla = new SLAResult(300);

        when(decisionMapper.toContext(alert)).thenReturn(context);
        when(ruleEvaluator.evaluate(context)).thenReturn(evaluation);
        when(assignmentManager.assign(context, evaluation)).thenReturn(assignment);
        when(slaManager.resolve(context, evaluation)).thenReturn(sla);
        
        // On simule la présence de l'alerte en base
        when(alertRepository.findById(UUID.fromString(alertId)))
                .thenReturn(Optional.of(mock(com.alertflow.decision.entity.AlertEntity.class)));

        // ACT
        Alert result = orchestrator.process(alert);

        // ASSERT
        assertEquals(AlertStatus.ASSIGNED, result.getStatus());
        assertEquals(Tier.TIER_2_STANDARD, result.getDecision().getTier());
        verify(alertRepository).save(any());
        verify(alertAssignmentRepository).save(any()); // On vérifie que l'assignation est loguée
    }
}