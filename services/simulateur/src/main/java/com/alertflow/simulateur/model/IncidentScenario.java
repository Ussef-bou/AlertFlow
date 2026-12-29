package com.alertflow.simulateur.model;

import java.util.List;

public record IncidentScenario(
        String incidentType,
        String department,
        List<String> scenarioIds,
        int minAlerts,
        int maxAlerts
) {
}