package com.alertflow.classification_service_java.producer;

import com.alertflow.classification_service_java.mapper.ClassificationMapper;
import com.omninetworks.alerting.v1.Alert;
import com.omninetworks.alerting.v1.ClassifyResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ClassifiedAlertProducer {

    private static final Logger log = LoggerFactory.getLogger(ClassifiedAlertProducer.class);

    private final KafkaTemplate<String, byte[]> kafkaTemplate;
    private final ClassificationMapper mapper;
    private final String topic;

    public ClassifiedAlertProducer(
            KafkaTemplate<String, byte[]> kafkaTemplate,
            ClassificationMapper mapper,
            @Value("${alertflow.kafka.alerts.classified}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.mapper = mapper;
        this.topic = topic;
    }

    public void publish(Alert alert, ClassifyResponse classification) {
        Alert classifiedAlert = mapper.toClassifiedAlert(alert, classification);
        byte[] serializedAlert = classifiedAlert.toByteArray();

        kafkaTemplate.send(topic, alert.getId(), serializedAlert)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info(" Alerte classifiée publiée sur {} : alertId={}, offset={}",
                                topic, alert.getId(), result.getRecordMetadata().offset());
                    } else {
                        log.error(" Échec de publication sur {} pour alertId={}",
                                topic, alert.getId(), ex);
                    }
                });
    }
}