package com.alertflow.classification_service_java.consumer;

import com.alertflow.classification_service_java.service.*;
import com.alertflow.classification_service_java.producer.ClassifiedAlertProducer;
import com.omninetworks.alerting.v1.Alert;
import com.omninetworks.alerting.v1.ClassifyResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment; // ← AJOUTER
import org.springframework.stereotype.Component;

@Component
public class EnrichedAlertConsumer {

    private static final Logger log = LoggerFactory.getLogger(EnrichedAlertConsumer.class);

    private final ClassificationOrchestrator orchestrator;
    private final ClassifiedAlertProducer producer;
    private final ClassificationPersistenceService persistenceService;

    public EnrichedAlertConsumer(
            ClassificationOrchestrator orchestrator,
            ClassifiedAlertProducer producer,
            ClassificationPersistenceService persistenceService
    ) {
        this.orchestrator = orchestrator;
        this.producer = producer;
        this.persistenceService = persistenceService;
    }

    @KafkaListener(
            topics = "${alertflow.kafka.alerts.enriched}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(Alert alert, Acknowledgment acknowledgment) { // ← AJOUTER le paramètre
        log.info("Received enriched alert: {}", alert.getId());

        try {
            ClassifyResponse result = orchestrator.classify(alert);
            persistenceService.persist(alert, result);
            producer.publish(alert, result);
            log.info("Alert {} classified as {}", alert.getId(), result.getSeverity());

            acknowledgment.acknowledge();

        } catch (Exception e) {
            log.error("Classification failed for alert {}", alert.getId(), e);

            throw e;
        }
    }
}