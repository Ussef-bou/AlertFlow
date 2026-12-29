package com.alertflow.notification.consumer;

import com.alertflow.notification.exception.ChannelDisabledException;
import com.alertflow.notification.exception.NotificationProcessingException;
import com.alertflow.notification.service.NotificationOrchestrator;
import com.google.protobuf.InvalidProtocolBufferException;
import com.omninetworks.alerting.v1.NotificationCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class NotificationCommandConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationCommandConsumer.class);

    private final NotificationOrchestrator orchestrator;

    public NotificationCommandConsumer(NotificationOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @KafkaListener(topics = "${notification.kafka.topic}")
    public void consume(byte[] payload, Acknowledgment acknowledgment) {

        try {
            NotificationCommand command = NotificationCommand.parseFrom(payload);

            log.info(
                    "NotificationCommand received: notificationId={}, alertId={}, channel={}",
                    command.getNotificationId(),
                    command.getAlertId(),
                    command.getChannel()
            );

            orchestrator.process(command);


            acknowledgment.acknowledge();

        } catch (ChannelDisabledException e) {

            log.warn("Channel disabled, acknowledging message: {}", e.getMessage());
            acknowledgment.acknowledge();

        } catch (InvalidProtocolBufferException e) {
            log.error("Invalid NotificationCommand received, acknowledging and moving on", e);
            acknowledgment.acknowledge();

        } catch (NotificationProcessingException e) {
            if (!e.isRetryable()) {

                log.warn("Non-retryable error, acknowledging: {}", e.getMessage());
                acknowledgment.acknowledge();
            } else {
                log.warn("Retryable error, letting handler decide: {}", e.getMessage());
                throw e;
            }

        } catch (Exception e) {

            log.error("Unexpected error during notification processing", e);
            throw e;
        }
    }
}