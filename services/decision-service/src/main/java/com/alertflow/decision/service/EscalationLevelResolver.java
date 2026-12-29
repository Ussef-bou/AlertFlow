package com.alertflow.decision.service;

import com.omninetworks.alerting.v1.Tier;
import org.springframework.stereotype.Component;

@Component
public class EscalationLevelResolver {

    public int resolve(Tier tier) {

        return switch (tier) {

            case TIER_1_AUTOMATED -> 1;
            case TIER_2_STANDARD -> 2;
            case TIER_3_CRITICAL -> 3;

            case TIER_UNSPECIFIED ->
                    throw new IllegalArgumentException(
                            "Tier unspecified"
                    );

            default ->
                    throw new IllegalArgumentException(
                            "Unsupported tier: " + tier
                    );
        };
    }
}