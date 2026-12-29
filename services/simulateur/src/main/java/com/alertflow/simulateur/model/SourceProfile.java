package com.alertflow.simulateur.model;

import java.util.List;

public record SourceProfile(
        String sourceId,
        String department,
        String type,
        double reliability,
        List<String> allowedScenarioIds
) {
}