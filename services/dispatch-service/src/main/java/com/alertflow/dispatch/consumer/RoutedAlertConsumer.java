package com.alertflow.dispatch.consumer;

import com.google.protobuf.InvalidProtocolBufferException;
import com.alertflow.dispatch.exception.DispatchProcessingException;
import com.alertflow.dispatch.service.DispatchOrchestrator;
import com.omninetworks.alerting.v1.Alert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RoutedAlertConsumer {

    private final DispatchOrchestrator dispatchOrchestrator;

    @KafkaListener(
            topics = "${dispatch.topics.input}",
            groupId = "${dispatch.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(byte[] payload, Acknowledgment acknowledgment) {
        try {
            log.info("Received routed alert ({} bytes)", payload != null ? payload.length : 0);

            Alert alert = deserialize(payload);
            validate(alert);

            dispatchOrchestrator.dispatch(alert);

            log.info("Alert dispatched successfully: {}", alert.getId());

            // Commit manuel du message
            acknowledgment.acknowledge();
            log.debug("Offset committed for alert: {}", alert.getId());

        } catch (Exception e) {
            log.error("Failed to process routed alert", e);
            // Ne pas faire ack → le message sera rejoué
            throw new DispatchProcessingException("Dispatch processing failed", e);
        }
    }

    private Alert deserialize(byte[] payload) {
        if (payload == null || payload.length == 0) {
            throw new DispatchProcessingException("Received empty Kafka payload");
        }

        try {
            return Alert.parseFrom(payload);
        } catch (InvalidProtocolBufferException exception) {
            log.error("Failed to deserialize Alert protobuf from {} bytes", payload.length);
            throw new DispatchProcessingException("Unable to deserialize Alert protobuf message", exception);
        }
    }

    private void validate(Alert alert) {
        if (alert.getId().isBlank()) {
            throw new DispatchProcessingException("Alert id must not be blank");
        }

        if (!alert.hasClassification()) {
            throw new DispatchProcessingException("Alert classification is missing: " + alert.getId());
        }

        if (!alert.hasDecision()) {
            throw new DispatchProcessingException("Alert decision is missing: " + alert.getId());
        }


        log.debug("Alert validated: id={}, severity={}, tier={}, assignedTo={}, escalationLevel={}",
                alert.getId(),
                alert.getClassification().getSeverity(),
                alert.getDecision().getTier(),
                alert.getDecision().getAssignedUserId().isEmpty() ? "Aucun" : alert.getDecision().getAssignedUserId(),
                alert.getDecision().getEscalationLevel()
        );
    }
}