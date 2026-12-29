package com.alertflow.dispatch.producer;

import com.google.protobuf.Timestamp;
import com.alertflow.dispatch.config.DispatchProperties;
import com.omninetworks.alerting.v1.NotificationCommand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationCommandProducer {

    private final KafkaTemplate<String, byte[]> kafkaTemplate;
    private final DispatchProperties properties;

    public void publish(NotificationCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("NotificationCommand must not be null");
        }

        if (command.getNotificationId().isBlank()) {
            throw new IllegalArgumentException("NotificationCommand notificationId must not be blank");
        }

        String topic = properties.getTopics().getOutput();

        log.info("Publishing notification command: {} to topic: {}",
                command.getNotificationId(), topic);

        kafkaTemplate.send(topic, command.getNotificationId(), command.toByteArray())
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Notification command published: {} to partition: {}, offset: {}",
                                command.getNotificationId(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset()
                        );
                    } else {
                        log.error("Failed to publish notification command: {}",
                                command.getNotificationId(), ex);
                    }
                });
    }
}