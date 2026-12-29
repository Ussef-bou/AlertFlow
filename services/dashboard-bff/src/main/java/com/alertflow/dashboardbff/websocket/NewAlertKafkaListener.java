    package com.alertflow.dashboardbff.websocket;

    import com.alertflow.dashboardbff.dto.AlertDetailsDto;
    import com.alertflow.dashboardbff.exception.AlertNotFoundException;
    import com.alertflow.dashboardbff.service.AlertQueryService;
    import lombok.RequiredArgsConstructor;
    import lombok.extern.slf4j.Slf4j;
    import org.apache.kafka.clients.consumer.ConsumerRecord;
    import org.springframework.kafka.annotation.KafkaListener;
    import org.springframework.messaging.simp.SimpMessagingTemplate;
    import org.springframework.stereotype.Component;

    import java.util.UUID;

    /**
     * Bridges Kafka -> WebSocket for real-time dashboard updates.
     *
     * Listens on "routed-notifications" (decision-service's output topic): by the time a
     * message lands there, severity/tier/assignment are all final, so this is the right
     * moment to tell the dashboard "a new/updated alert exists". The message key is treated
     * as the alert's UUID (see KafkaConsumerConfig for the reasoning); the full row is then
     * re-read from Postgres and broadcast, since the pipeline's Protobuf wire format is
     * intentionally not a compile dependency of this BFF.
     */
    @Component
    @RequiredArgsConstructor
    @Slf4j
    public class NewAlertKafkaListener {

        private final AlertQueryService alertQueryService;
        private final SimpMessagingTemplate messagingTemplate;

        @KafkaListener(
                topics = "${alertflow.realtime.topic}",
                groupId = "${alertflow.realtime.consumer-group}",
                containerFactory = "alertSignalListenerFactory"
        )
        public void onDecisionRecord(ConsumerRecord<String, byte[]> record) {
            String key = record.key();
            if (key == null || key.isBlank()) {
                log.warn("Received a record on {} with no key - cannot resolve alertId, skipping WebSocket push", record.topic());
                return;
            }

            try {
                UUID alertId = UUID.fromString(key);
                AlertDetailsDto details = alertQueryService.getAlertDetails(alertId);
                messagingTemplate.convertAndSend("/topic/alerts", details);
                log.debug("Pushed real-time update for alert {} to /topic/alerts", alertId);
            } catch (IllegalArgumentException e) {
                log.warn("Kafka record key '{}' on topic {} is not a valid UUID - skipping. " +
                        "If AlertFlow's producers key messages differently, update NewAlertKafkaListener.", key, record.topic());
            } catch (AlertNotFoundException e) {
                // Benign race: the Kafka message can arrive a few milliseconds before the
                // decision-service's own DB write commits. Not an error worth logging loudly.
                log.debug("Alert {} referenced on Kafka not yet visible in Postgres, will appear on next event", key);
            } catch (Exception e) {
                log.error("Unexpected error pushing real-time update for alert {}", key, e);
            }
        }
    }
