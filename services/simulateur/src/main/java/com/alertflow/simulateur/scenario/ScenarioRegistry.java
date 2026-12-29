package com.alertflow.simulateur.scenario;

import com.alertflow.simulateur.model.AlertScenario;
import com.alertflow.simulateur.model.SourceProfile;
import com.alertflow.simulateur.model.IncidentScenario;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class ScenarioRegistry {

    private final List<SourceProfile> sources = List.of(

            // =========================
            // IT
            // =========================

            new SourceProfile(
                    "monitoring-prod-01",
                    "IT",
                    "Monitoring serveur",
                    0.98,
                    List.of(
                            "IT_CPU_HIGH",
                            "IT_MEMORY_HIGH",
                            "IT_DISK_HIGH",
                            "IT_SERVER_DOWN"
                    )
            ),

            new SourceProfile(
                    "monitoring-network-01",
                    "IT",
                    "Monitoring réseau",
                    0.96,
                    List.of(
                            "IT_NETWORK_LATENCY",
                            "IT_PACKET_LOSS"
                    )
            ),

            // =========================
            // FINANCE
            // =========================

            new SourceProfile(
                    "fraud-engine-01",
                    "Finance",
                    "Détection fraude",
                    0.97,
                    List.of(
                            "FIN_FRAUD",
                            "FIN_SUSPICIOUS_ACTIVITY",
                            "FIN_SUSPICIOUS_TRANSACTIONS"
                    )
            ),

            new SourceProfile(
                    "transaction-monitor-01",
                    "Finance",
                    "Monitoring transactions",
                    0.94,
                    List.of(
                            "FIN_TRANSACTION_VOLUME",
                            "FIN_TRANSACTION_AMOUNT"
                    )
            ),

            // =========================
            // AGRICULTURE
            // =========================

            new SourceProfile(
                    "agri-sensor-01",
                    "Agricole",
                    "Capteurs agricoles",
                    0.92,
                    List.of(
                            "AGR_LOW_HUMIDITY",
                            "AGR_HIGH_SOIL_TEMPERATURE"
                    )
            ),

            new SourceProfile(
                    "agri-weather-01",
                    "Agricole",
                    "Station météorologique",
                    0.90,
                    List.of(
                            "AGR_HIGH_TEMPERATURE",
                            "AGR_STRONG_WIND"
                    )
            ),

            // =========================
            // MARITIME
            // =========================

            new SourceProfile(
                    "maritime-station-01",
                    "Maritime",
                    "Station maritime",
                    0.95,
                    List.of(
                            "SEA_HIGH_WAVES",
                            "SEA_STRONG_WIND",
                            "SEA_LOW_VISIBILITY",
                            "SEA_ABNORMAL_WATER_TEMPERATURE"
                    )
            ),

            // =========================
            // SANTE
            // =========================

            new SourceProfile(
                    "medical-monitor-01",
                    "Sante",
                    "Monitoring médical",
                    0.97,
                    List.of(
                            "HEALTH_LOW_OXYGEN",
                            "HEALTH_HIGH_TEMPERATURE",
                            "HEALTH_HIGH_HEART_RATE"
                    )
            ),

            // =========================
            // SECURITE
            // =========================

            new SourceProfile(
                    "security-system-01",
                    "Securite",
                    "Système de sécurité",
                    0.96,
                    List.of(
                            "SEC_INTRUSION",
                            "SEC_INTRUSION_SCORE",
                            "SEC_SUSPICIOUS_ACTIVITY"
                    )
            ),

            new SourceProfile(
                    "security-auth-01",
                    "Securite",
                    "Monitoring authentification",
                    0.93,
                    List.of(
                            "SEC_FAILED_LOGINS",
                            "SEC_UNUSUAL_LOGIN"
                    )
            )
    );

    private final List<AlertScenario> scenarios = List.of(

            // =========================
            // IT
            // =========================

            new AlertScenario(
                    "IT_CPU_HIGH",
                    "IT",
                    "Utilisation CPU élevée",
                    "Le serveur présente une utilisation CPU anormalement élevée.",
                    () -> Map.of(
                            "cpu_usage",
                            String.valueOf(randomInt(60, 100))
                    )
            ),

            new AlertScenario(
                    "IT_MEMORY_HIGH",
                    "IT",
                    "Utilisation mémoire élevée",
                    "La mémoire du serveur est fortement sollicitée.",
                    () -> Map.of(
                            "memory_usage",
                            String.valueOf(randomInt(60, 100))
                    )
            ),

            new AlertScenario(
                    "IT_DISK_HIGH",
                    "IT",
                    "Espace disque faible",
                    "L'espace disque disponible devient faible.",
                    () -> Map.of(
                            "disk_usage",
                            String.valueOf(randomInt(70, 100))
                    )
            ),

            new AlertScenario(
                    "IT_SERVER_DOWN",
                    "IT",
                    "Serveur de production inaccessible",
                    "Le serveur applicatif principal ne répond plus.",
                    () -> Map.of(
                            "availability",
                            "0"
                    )
            ),

            // =========================
            // FINANCE
            // =========================

            new AlertScenario(
                    "FIN_FRAUD",
                    "Finance",
                    "Activité potentiellement frauduleuse",
                    "Le système de surveillance détecte une activité inhabituelle.",
                    () -> Map.of(
                            "fraud_score",
                            String.valueOf(randomInt(60, 100))
                    )
            ),

            new AlertScenario(
                    "FIN_TRANSACTION_VOLUME",
                    "Finance",
                    "Volume de transactions inhabituel",
                    "Le nombre de transactions dépasse le comportement habituel.",
                    () -> Map.of(
                            "transactions_per_minute",
                            String.valueOf(randomInt(200, 2000))
                    )
            ),

            // =========================
            // AGRICULTURE
            // =========================

            new AlertScenario(
                    "AGR_LOW_HUMIDITY",
                    "Agricole",
                    "Humidité du sol faible",
                    "Le capteur indique une humidité du sol inhabituellement faible.",
                    () -> Map.of(
                            "soil_humidity",
                            String.valueOf(randomInt(5, 50))
                    )
            ),

            new AlertScenario(
                    "AGR_HIGH_TEMPERATURE",
                    "Agricole",
                    "Température élevée",
                    "La température mesurée dépasse les valeurs habituelles.",
                    () -> Map.of(
                            "air_temperature",
                            String.valueOf(randomInt(30, 50))
                    )
            ),

            new AlertScenario(
                    "AGR_STRONG_WIND",
                    "Agricole",
                    "Vent fort détecté",
                    "La station météorologique détecte un vent important.",
                    () -> Map.of(
                            "wind_speed_kmh",
                            String.valueOf(randomInt(50, 140))
                    )
            ),

            // =========================
            // MARITIME
            // =========================

            new AlertScenario(
                    "SEA_HIGH_WAVES",
                    "Maritime",
                    "Hauteur de vague élevée",
                    "La station maritime détecte des vagues importantes.",
                    () -> Map.of(
                            "wave_height_m",
                            String.valueOf(randomInt(3, 12))
                    )
            ),

            new AlertScenario(
                    "SEA_STRONG_WIND",
                    "Maritime",
                    "Vent maritime fort",
                    "Des vents importants sont détectés en mer.",
                    () -> Map.of(
                            "wind_speed_knots",
                            String.valueOf(randomInt(30, 80))
                    )
            ),

            new AlertScenario(
                    "SEA_LOW_VISIBILITY",
                    "Maritime",
                    "Visibilité faible",
                    "La visibilité mesurée devient faible.",
                    () -> Map.of(
                            "visibility_m",
                            String.valueOf(randomInt(100, 1500))
                    )
            ),

            // =========================
            // SANTE
            // =========================

            new AlertScenario(
                    "HEALTH_LOW_OXYGEN",
                    "Sante",
                    "Saturation en oxygène basse",
                    "Le dispositif médical signale une saturation inhabituelle.",
                    () -> Map.of(
                            "oxygen_saturation",
                            String.valueOf(randomInt(84, 95))
                    )
            ),

            new AlertScenario(
                    "HEALTH_HIGH_TEMPERATURE",
                    "Sante",
                    "Température élevée",
                    "Le dispositif médical signale une température inhabituelle.",
                    () -> Map.of(
                            "body_temperature",
                            String.valueOf(randomInt(38, 41))
                    )
            ),

            new AlertScenario(
                    "HEALTH_HIGH_HEART_RATE",
                    "Sante",
                    "Fréquence cardiaque élevée",
                    "Le dispositif médical détecte une fréquence inhabituelle.",
                    () -> Map.of(
                            "heart_rate",
                            String.valueOf(randomInt(110, 180))
                    )
            ),
            new AlertScenario(
                    "IT_NETWORK_LATENCY",
                    "IT",
                    "Latence réseau élevée",
                    "Le système détecte une latence réseau anormalement élevée.",
                    () -> Map.of(
                            "network_latency_ms",
                            String.valueOf(randomInt(100, 800))
                    )
            ),

            new AlertScenario(
                    "IT_PACKET_LOSS",
                    "IT",
                    "Pertes de paquets réseau",
                    "Le système détecte des pertes de paquets inhabituelles.",
                    () -> Map.of(
                            "packet_loss_percent",
                            String.valueOf(randomInt(5, 40))
                    )
            ),
            new AlertScenario(
                    "FIN_SUSPICIOUS_ACTIVITY",
                    "Finance",
                    "Activité financière inhabituelle",
                    "Une activité inhabituelle est détectée.",
                    () -> Map.of(
                            "activity_score",
                            String.valueOf(randomInt(60, 100))
                    )
            ),

            new AlertScenario(
                    "FIN_SUSPICIOUS_TRANSACTIONS",
                    "Finance",
                    "Transactions suspectes détectées",
                    "Plusieurs transactions présentent un comportement inhabituel.",
                    () -> Map.of(
                            "suspicious_transactions",
                            String.valueOf(randomInt(5, 50))
                    )
            ),

            new AlertScenario(
                    "FIN_TRANSACTION_AMOUNT",
                    "Finance",
                    "Montant de transaction inhabituel",
                    "Le système détecte un montant inhabituel.",
                    () -> Map.of(
                            "transaction_amount",
                            String.valueOf(randomInt(10_000, 200_000))
                    )
            ),
            new AlertScenario(
                    "AGR_HIGH_SOIL_TEMPERATURE",
                    "Agricole",
                    "Température du sol élevée",
                    "Le capteur indique une température du sol inhabituelle.",
                    () -> Map.of(
                            "soil_temperature",
                            String.valueOf(randomInt(30, 55))
                    )
            ),
            new AlertScenario(
                    "SEA_ABNORMAL_WATER_TEMPERATURE",
                    "Maritime",
                    "Température de l'eau inhabituelle",
                    "La station maritime détecte une température inhabituelle.",
                    () -> Map.of(
                            "water_temperature",
                            String.valueOf(randomInt(5, 35))
                    )
            ),
            new AlertScenario(
                    "SEC_SUSPICIOUS_ACTIVITY",
                    "Securite",
                    "Activité suspecte détectée",
                    "Le système de sécurité détecte une activité inhabituelle.",
                    () -> Map.of(
                            "suspicious_activity_score",
                            String.valueOf(randomInt(60, 100))
                    )
            ),

            new AlertScenario(
                    "SEC_UNUSUAL_LOGIN",
                    "Securite",
                    "Connexion inhabituelle détectée",
                    "Le système détecte une tentative de connexion inhabituelle.",
                    () -> Map.of(
                            "login_risk_score",
                            String.valueOf(randomInt(60, 100))
                    )
            ),
            // =========================
            // SECURITE
            // =========================

            new AlertScenario(
                    "SEC_INTRUSION",
                    "Securite",
                    "Tentatives d'intrusion détectées",
                    "Le système de sécurité détecte plusieurs tentatives suspectes.",
                    () -> Map.of(
                            "intrusion_attempts",
                            String.valueOf(randomInt(5, 100))
                    )
            ),

            new AlertScenario(
                    "SEC_INTRUSION_SCORE",
                    "Securite",
                    "Score d'intrusion élevé",
                    "Le système de sécurité détecte une activité suspecte.",
                    () -> Map.of(
                            "intrusion_score",
                            String.valueOf(randomInt(60, 100))
                    )
            ),

            new AlertScenario(
                    "SEC_FAILED_LOGINS",
                    "Securite",
                    "Nombre élevé d'échecs d'authentification",
                    "Le système détecte un nombre inhabituel d'échecs de connexion.",
                    () -> Map.of(
                            "failed_logins",
                            String.valueOf(randomInt(10, 200))
                    )
            )
    );

    public List<SourceProfile> getSources() {
        return sources;
    }





    public SourceProfile randomSource() {
        return sources.get(
                ThreadLocalRandom.current().nextInt(sources.size())
        );
    }
    private final List<IncidentScenario> incidents = List.of(

            new IncidentScenario(
                    "IT_SERVER_FAILURE",
                    "IT",
                    List.of(
                            "IT_CPU_HIGH",
                            "IT_MEMORY_HIGH",
                            "IT_NETWORK_LATENCY",
                            "IT_SERVER_DOWN"
                    ),
                    2,
                    4
            ),

            new IncidentScenario(
                    "FIN_FRAUD_EVENT",
                    "Finance",
                    List.of(
                            "FIN_FRAUD",
                            "FIN_SUSPICIOUS_ACTIVITY",
                            "FIN_SUSPICIOUS_TRANSACTIONS"
                    ),
                    2,
                    3
            ),

            new IncidentScenario(
                    "AGR_ENVIRONMENTAL_STRESS",
                    "Agricole",
                    List.of(
                            "AGR_LOW_HUMIDITY",
                            "AGR_HIGH_TEMPERATURE",
                            "AGR_STRONG_WIND"
                    ),
                    2,
                    3
            ),

            new IncidentScenario(
                    "MARITIME_BAD_WEATHER",
                    "Maritime",
                    List.of(
                            "SEA_HIGH_WAVES",
                            "SEA_STRONG_WIND",
                            "SEA_LOW_VISIBILITY"
                    ),
                    2,
                    3
            ),

            new IncidentScenario(
                    "HEALTH_PATIENT_ALERT",
                    "Sante",
                    List.of(
                            "HEALTH_LOW_OXYGEN",
                            "HEALTH_HIGH_TEMPERATURE",
                            "HEALTH_HIGH_HEART_RATE"
                    ),
                    2,
                    3
            ),

            new IncidentScenario(
                    "SECURITY_INCIDENT",
                    "Securite",
                    List.of(
                            "SEC_INTRUSION",
                            "SEC_INTRUSION_SCORE",
                            "SEC_FAILED_LOGINS",
                            "SEC_SUSPICIOUS_ACTIVITY"
                    ),
                    2,
                    4
            )
    );

    public AlertScenario getScenario(String scenarioId) {

        return scenarios.stream()
                .filter(s -> s.scenarioId().equals(scenarioId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Scénario inconnu : " + scenarioId
                ));
    }
    public AlertScenario randomScenario(SourceProfile source) {

        List<String> allowedIds = source.allowedScenarioIds();

        if (allowedIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Aucun scénario autorisé pour la source : "
                            + source.sourceId()
            );
        }

        String scenarioId = allowedIds.get(
                ThreadLocalRandom.current().nextInt(allowedIds.size())
        );

        AlertScenario scenario = getScenario(scenarioId);

        if (!scenario.department().equals(source.department())) {
            throw new IllegalStateException(
                    "Le scénario " + scenarioId
                            + " n'appartient pas au département "
                            + source.department()
            );
        }

        return scenario;
    }
    public List<IncidentScenario> getIncidents() {
        return incidents;
    }
    public IncidentScenario randomIncident() {

        return incidents.get(
                ThreadLocalRandom.current().nextInt(
                        incidents.size()
                )
        );
    }

    private static int randomInt(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }
}