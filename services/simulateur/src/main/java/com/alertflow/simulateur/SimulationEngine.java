package com.alertflow.simulateur.scenario;

import com.alertflow.simulateur.config.SimulationProperties;
import com.alertflow.simulateur.model.GeneratedAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class SimulationEngine {

    private static final Logger log =
            LoggerFactory.getLogger(SimulationEngine.class);

    private final ScenarioEngine scenarioEngine;
    private final IncidentEngine incidentEngine;
    private final DuplicateEngine duplicateEngine;
    private final SimulationProperties properties;

    public SimulationEngine(
            ScenarioEngine scenarioEngine,
            IncidentEngine incidentEngine,
            DuplicateEngine duplicateEngine,
            SimulationProperties properties
    ) {
        this.scenarioEngine = scenarioEngine;
        this.incidentEngine = incidentEngine;
        this.duplicateEngine = duplicateEngine;
        this.properties = properties;
    }

    public List<GeneratedAlert> generate() {

        double random =
                ThreadLocalRandom.current().nextDouble();



        if (random < properties.incidentRatio()) {

            List<GeneratedAlert> alerts =
                    incidentEngine.generateIncident();

            log.info(
                    "[SIMULATION] Incident généré : {} alertes, correlationId={}",
                    alerts.size(),
                    alerts.get(0).correlationId()
            );

            return alerts;
        }

        if (random <
                properties.incidentRatio()
                        + properties.duplicateRatio()) {

            List<GeneratedAlert> alerts =
                    duplicateEngine.generateDuplicates();

            log.info(
                    "[SIMULATION] Duplicate généré : {} occurrences, alertId={}",
                    alerts.size(),
                    alerts.get(0).alertId()
            );

            return alerts;
        }

        GeneratedAlert alert =
                scenarioEngine.generate();

        log.info(
                "[SIMULATION] Alerte indépendante : scenario={}, alertId={}",
                alert.title(),
                alert.alertId()
        );

        return List.of(alert);
    }
}