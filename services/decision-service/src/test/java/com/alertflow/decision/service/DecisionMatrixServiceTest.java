package com.alertflow.decision.service;

import com.alertflow.decision.exception.DecisionProcessingException;
import com.alertflow.decision.model.DecisionContext;
import com.alertflow.decision.model.DecisionEvaluation;
import com.alertflow.decision.model.DecisionMatrixRule;
import com.alertflow.decision.repository.DecisionMatrixRepository;
import com.omninetworks.alerting.v1.CriticalityLevel;
import com.omninetworks.alerting.v1.Severity;
import com.omninetworks.alerting.v1.Tier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DecisionMatrixServiceTest {

    @Mock
    private DecisionMatrixRepository repository;

    @InjectMocks
    private DecisionMatrixService service;

    @Test
    void shouldReturnCriticalTierWhenRuleExists() {
        DecisionContext context = new DecisionContext(
                "alert-1", "corr-1", "IT", Severity.CRITICAL, 0.9,
                0.9, 0.9, 5, 2, false, 0, "CRITICAL", 0.8
        );
        DecisionMatrixRule rule = new DecisionMatrixRule(
                UUID.randomUUID(), Severity.CRITICAL,
                CriticalityLevel.HIGH, true, Tier.TIER_3_CRITICAL
        );
        when(repository.findByCombination(Severity.CRITICAL, CriticalityLevel.HIGH, true))
                .thenReturn(Optional.of(rule));

        DecisionEvaluation result = service.evaluate(context, CriticalityLevel.HIGH);

        assertNotNull(result);
        assertEquals(Tier.TIER_3_CRITICAL, result.tier());
        verify(repository, times(1))
                .findByCombination(Severity.CRITICAL, CriticalityLevel.HIGH, true);
    }

    @Test
    void shouldThrowExceptionWhenNoRuleFound() {
        DecisionContext context = new DecisionContext(
                "alert-1", "corr-1", "IT", Severity.INFO, 0.5,
                0.5, 0.5, 1, 0, false, 0, "INFO", 0.1
        );

        // Utilisation correcte des matchers pour les primitifs (boolean -> anyBoolean)
        when(repository.findByCombination(any(Severity.class), any(CriticalityLevel.class), anyBoolean()))
                .thenReturn(Optional.empty());

        assertThrows(DecisionProcessingException.class,
                () -> service.evaluate(context, CriticalityLevel.LOW));
    }
}