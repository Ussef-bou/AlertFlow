package com.alertflow.decision.messaging;

import com.alertflow.decision.service.DecisionOrchestrator;
import com.omninetworks.alerting.v1.Alert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
@Component
@RequiredArgsConstructor
@Slf4j
public class DecisionKafkaConsumer {

    private final DecisionOrchestrator decisionOrchestrator;
    private final DecisionKafkaProducer decisionKafkaProducer;

    @KafkaListener(
            topics = "${decision.kafka.input-topic}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(byte[] payload, Acknowledgment acknowledgment) {

        try {
            Alert alert = Alert.parseFrom(payload);
            log.info("Alert recue: {}", alert.getId());

            Alert decidedAlert = decisionOrchestrator.process(alert);
            decisionKafkaProducer.publish(decidedAlert);

            log.info("Alerte est publiée avec succés {}", alert.getId());

            acknowledgment.acknowledge();

        } catch (Exception e) {
            log.error("Echec de publication", e);

            throw new IllegalStateException("Decision processing failed", e);
        }
    }
}