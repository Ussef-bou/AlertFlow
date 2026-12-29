package com.alertflow.simulateur.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "simulateur")
public record SimulationProperties(
        Mode mode,
        int alertCount,
        long delayMs,
        Transport transport,
        double restRatio,
        double incidentRatio,
        double duplicateRatio
) {

    public enum Mode {
        BATCH,
        CONTINUOUS
    }

    public enum Transport {
        REST,
        GRPC,
        MIXED
    }
}