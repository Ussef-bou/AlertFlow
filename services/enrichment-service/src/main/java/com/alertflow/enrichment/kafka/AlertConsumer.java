package com.alertflow.enrichment.kafka;

import com.alertflow.enrichment.model.RawAlert;
import com.alertflow.enrichment.orchestrator.EnrichmentOrchestrator;
import com.alertflow.enrichment.producer.EnrichedAlertProducer;
import com.omninetworks.alerting.v1.Alert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlertConsumer {

    private final EnrichmentOrchestrator enrichmentOrchestrator;
    private final EnrichedAlertProducer alertProducer;

    @KafkaListener(
            topics = "${kafka.topics.alerts.received}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(byte[] message) {

        log.info("Alerte reçue depuis raw-alerts");

        try {

            Alert alert = Alert.parseFrom(message);

            RawAlert rawAlert = new RawAlert(
                    alert.getId(),
                    alert.getCorrelationId(),
                    alert.getSource().getSourceId(),
                    alert.getDepartment(),
                    alert.getTitle(),
                    alert.getDescription(),
                    alert.getRawMetricsMap(),
                    alert.getConfidentialityLevel()
            );

            Alert enrichedAlert =
                    enrichmentOrchestrator.enrich(rawAlert);

            alertProducer.publish(enrichedAlert);

            log.info(
                    "Alerte enrichie publiée  : alertId={}",
                    enrichedAlert.getId()
            );

        } catch (Exception e) {

            log.error(
                    "Erreur lors de l'enrichissement de l'alerte",
                    e
            );
        }
    }
}