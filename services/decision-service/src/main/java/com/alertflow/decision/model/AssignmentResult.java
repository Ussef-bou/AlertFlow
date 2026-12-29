package com.alertflow.decision.model;

import java.util.List;

public record AssignmentResult(
        String assignedUserId,
        List<String> fallbackUserIds,
        boolean assigned
) {

    public static AssignmentResult assigned(String userId) {
        return new AssignmentResult(
                userId,
                List.of(),
                true
        );
    }

    public static AssignmentResult fallback(List<String> userIds) {
        return new AssignmentResult(
                null,
                userIds,
                false
        );
    }

    public static AssignmentResult none() {
        return new AssignmentResult(
                null,
                List.of(),
                false
        );
    }
}