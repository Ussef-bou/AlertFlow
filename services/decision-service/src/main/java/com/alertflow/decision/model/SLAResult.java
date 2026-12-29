    package com.alertflow.decision.model;

    public record SLAResult(
            int responseTimeSeconds
    ) {
        public SLAResult {
            if (responseTimeSeconds <= 0) {
                throw new IllegalArgumentException(
                        "Response time must be greater than zero"
                );
            }
        }
    }