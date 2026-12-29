package com.alertflow.decision.mapper;

import com.alertflow.decision.model.DecisionMatrixRule;
import com.alertflow.decision.entity.DecisionMatrixRuleEntity;
import com.omninetworks.alerting.v1.CriticalityLevel;
import com.omninetworks.alerting.v1.Severity;
import com.omninetworks.alerting.v1.Tier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DecisionMatrixPersistenceMapper {

    public DecisionMatrixRule toDomain(
            DecisionMatrixRuleEntity entity
    ) {
        return new DecisionMatrixRule(
                entity.getId(),
                parseSeverity(entity.getSeverity()),
                parseCriticalityLevel(entity.getCriticalityLevel()),
                entity.isCorrelated(),
                parseTier(entity.getTier())
        );
    }


    private Severity parseSeverity(String severity) {
        if (severity == null) {
            log.warn("Severity is null, using default MINOR");
            return Severity.MINOR;
        }
        try {
            return Severity.valueOf(severity);
        } catch (IllegalArgumentException e) {
            log.warn("Unknown severity '{}' in database, using MINOR as fallback", severity);
            return Severity.MINOR;
        }
    }


    private CriticalityLevel parseCriticalityLevel(String level) {
        if (level == null) {
            log.warn("Criticality level is null, using default MEDIUM");
            return CriticalityLevel.MEDIUM;
        }
        try {
            return CriticalityLevel.valueOf(level);
        } catch (IllegalArgumentException e) {
            log.warn("Unknown criticality level '{}' in database, using MEDIUM as fallback", level);
            return CriticalityLevel.MEDIUM;
        }
    }


    private Tier parseTier(String tier) {
        if (tier == null) {
            log.warn("Tier is null, using default TIER_2_STANDARD");
            return Tier.TIER_2_STANDARD;
        }


        String cleanTier = tier.trim().toUpperCase();

        try {
            return Tier.valueOf(cleanTier);
        } catch (IllegalArgumentException e) {

            if ("TIER_0_INFORMATION".equals(cleanTier)) {
                log.warn("TIER_0_INFORMATION found in database, mapping to TIER_2_STANDARD");
                return Tier.TIER_2_STANDARD;
            }


            log.warn("Unknown tier '{}' in database, using TIER_2_STANDARD as fallback", tier);
            return Tier.TIER_2_STANDARD;
        }
    }
}