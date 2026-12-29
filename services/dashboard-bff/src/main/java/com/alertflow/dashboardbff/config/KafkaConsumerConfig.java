package com.alertflow.dashboardbff.config;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;

import java.util.Map;

/**
 * The dashboard-bff deliberately does NOT depend on AlertFlow's shared Protobuf schema.
 * It consumes the "routed-notifications" topic (decision-service's output) purely as a
 * change signal: the message key is expected to be the alert's UUID (AlertFlow's existing
 * producers key every alert-related message by alertId to preserve per-alert ordering).
 * On receipt, NewAlertKafkaListener re-reads the full row from Postgres rather than
 * deserializing the Protobuf payload - one less coupling point between this read-only
 * BFF and the pipeline's wire format. If that key assumption ever changes upstream,
 * update NewAlertKafkaListener accordingly.
 */
@Configuration
@EnableKafka
public class KafkaConsumerConfig {

    @Bean
    public ConsumerFactory<String, byte[]> alertSignalConsumerFactory(
            @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers,
            @Value("${alertflow.realtime.consumer-group}") String groupId) {
        Map<String, Object> props = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                ConsumerConfig.GROUP_ID_CONFIG, groupId,
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ByteArrayDeserializer.class,
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest"
        );
        return new DefaultKafkaConsumerFactory<>(props);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, byte[]> alertSignalListenerFactory(
            ConsumerFactory<String, byte[]> alertSignalConsumerFactory) {
        ConcurrentKafkaListenerContainerFactory<String, byte[]> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(alertSignalConsumerFactory);
        return factory;
    }
}
