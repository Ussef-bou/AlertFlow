package com.alertflow.simulateur.scenario;

import com.alertflow.simulateur.model.AlertScenario;
import com.alertflow.simulateur.model.GeneratedAlert;
import com.alertflow.simulateur.model.IncidentScenario;
import com.alertflow.simulateur.model.SourceProfile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Component
public class IncidentEngine {

    private final ScenarioRegistry registry;

    public IncidentEngine(ScenarioRegistry registry) {
        this.registry = registry;
    }

    public List<GeneratedAlert> generateIncident() {

        IncidentScenario incident =
                registry.randomIncident();

        String correlationId =
                UUID.randomUUID().toString();

        List<String> scenarioIds =
                new ArrayList<>(incident.scenarioIds());

        Collections.shuffle(scenarioIds);

        int alertCount =
                Math.min(
                        scenarioIds.size(),
                        incident.minAlerts()
                                + (int) (
                                Math.random()
                                        * (
                                        incident.maxAlerts()
                                                - incident.minAlerts()
                                                + 1
                                )
                        )
                );

        List<GeneratedAlert> alerts = new ArrayList<>();

        for (int i = 0; i < alertCount; i++) {

            AlertScenario scenario =
                    registry.getScenario(scenarioIds.get(i));

            SourceProfile source =
                    findCompatibleSource(scenario);

            GeneratedAlert alert =
                    new GeneratedAlert(
                            UUID.randomUUID().toString(),
                            source.sourceId(),
                            source.department(),
                            scenario.title(),
                            scenario.description(),
                            scenario.generateMetrics(),
                            correlationId
                    );

            alerts.add(alert);
        }

        return alerts;
    }

    private SourceProfile findCompatibleSource(
            AlertScenario scenario
    ) {

        List<SourceProfile> compatibleSources =
                registry.getSources()
                        .stream()
                        .filter(source ->
                                source.department()
                                        .equals(scenario.department())
                                        &&
                                source.allowedScenarioIds()
                                        .contains(scenario.scenarioId())
                        )
                        .toList();

        if (compatibleSources.isEmpty()) {
            throw new IllegalStateException(
                    "Aucune source compatible avec le scénario : "
                            + scenario.scenarioId()
            );
        }

        return compatibleSources.get(
                (int) (
                        Math.random()
                                * compatibleSources.size()
                )
        );
    }
}