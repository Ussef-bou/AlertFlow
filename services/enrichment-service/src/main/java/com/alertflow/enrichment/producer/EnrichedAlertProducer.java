package com.alertflow.enrichment.producer;

import com.omninetworks.alerting.v1.Alert;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EnrichedAlertProducer {

    private final KafkaTemplate<String, byte[]> kafkaTemplate;

    @Value("${kafka.topics.alerts.enriched}")
    private String enrichedAlertsTopic;

    public void publish(Alert alert) {

        kafkaTemplate.send(
                enrichedAlertsTopic,
                alert.getId(),
                alert.toByteArray()
        );
    }
}