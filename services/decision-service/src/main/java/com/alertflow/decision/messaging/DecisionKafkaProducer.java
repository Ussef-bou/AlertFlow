package com.alertflow.decision.messaging;

import com.alertflow.decision.config.DecisionProperties;
import com.omninetworks.alerting.v1.Alert;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
@Component
@RequiredArgsConstructor
@Slf4j
public class DecisionKafkaProducer {

    private final KafkaTemplate<String, byte[]> kafkaTemplate;
    private final DecisionProperties properties;

    public void publish(Alert alert) {
        log.info("Publishing decision for alert: {} to topic: {}",
                alert.getId(), properties.getKafka().getOutputTopic());

        kafkaTemplate.send(
                properties.getKafka().getOutputTopic(),
                alert.getId(),
                alert.toByteArray()
        ).whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Successfully published alert: {} to partition: {}, offset: {}",
                        alert.getId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to publish alert: {}", alert.getId(), ex);
            }
        });
    }
}