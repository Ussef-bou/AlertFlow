package com.alertflow.simulateur.scenario;

import com.alertflow.simulateur.model.AlertScenario;
import com.alertflow.simulateur.model.GeneratedAlert;
import com.alertflow.simulateur.model.SourceProfile;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ScenarioEngine {

    private final ScenarioRegistry registry;

    public ScenarioEngine(ScenarioRegistry registry) {
        this.registry = registry;
    }

    public GeneratedAlert generate() {

        SourceProfile source = registry.randomSource();

        AlertScenario scenario =
                registry.randomScenario(source);

        return new GeneratedAlert(
                UUID.randomUUID().toString(),
                source.sourceId(),
                source.department(),
                scenario.title(),
                scenario.description(),
                scenario.generateMetrics(),
                ""
        );
    }
}