package com.alertflow.simulateur.model;

import java.util.Map;
import java.util.function.Supplier;

public record AlertScenario(
        String scenarioId,
        String department,
        String title,
        String description,
        Supplier<Map<String, String>> metricsSupplier
) {

    public Map<String, String> generateMetrics() {
        return metricsSupplier.get();
    }
}