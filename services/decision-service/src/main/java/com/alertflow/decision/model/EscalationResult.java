package com.alertflow.decision.model;

public record EscalationResult(
        boolean escalationRequired,
        int nextEscalationLevel
) {

    public static EscalationResult none() {
        return new EscalationResult(
                false,
                0
        );
    }

    public static EscalationResult escalate(
            int nextLevel
    ) {
        return new EscalationResult(
                true,
                nextLevel
        );
    }
}