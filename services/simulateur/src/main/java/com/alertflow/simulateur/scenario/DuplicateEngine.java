    package com.alertflow.simulateur.scenario;

    import com.alertflow.simulateur.model.GeneratedAlert;
    import org.springframework.stereotype.Component;

    import java.util.ArrayList;
    import java.util.List;
    import java.util.concurrent.ThreadLocalRandom;

    @Component
    public class DuplicateEngine {

        private final ScenarioEngine scenarioEngine;

        public DuplicateEngine(ScenarioEngine scenarioEngine) {
            this.scenarioEngine = scenarioEngine;
        }

        public List<GeneratedAlert> generateDuplicates() {

            GeneratedAlert original = scenarioEngine.generate();

            int duplicateCount =
                    ThreadLocalRandom.current().nextInt(2, 4);

            List<GeneratedAlert> alerts = new ArrayList<>();

            alerts.add(original);

            for (int i = 0; i < duplicateCount; i++) {

                alerts.add(
                        new GeneratedAlert(
                                original.alertId(),
                                original.sourceId(),
                                original.department(),
                                original.title(),
                                original.description(),
                                original.rawMetrics(),
                                original.correlationId()
                        )
                );
            }

            return alerts;
        }
    }