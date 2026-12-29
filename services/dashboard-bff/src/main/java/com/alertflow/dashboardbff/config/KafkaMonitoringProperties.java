package com.alertflow.dashboardbff.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Which (consumer-group, topic) pairs the dashboard should report lag for.
 * Defaults match AlertFlow's current topic/consumer-group naming convention
 * (see application.yml) - override there if a service or topic is renamed.
 */
@ConfigurationProperties(prefix = "alertflow.kafka-monitoring")
@Data
public class KafkaMonitoringProperties {

    private List<Pair> pairs = new ArrayList<>();

    @Data
    public static class Pair {
        private String consumerGroup;
        private String topic;
    }
}
