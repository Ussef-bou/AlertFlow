package com.alertflow.dashboardbff.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({KafkaMonitoringProperties.class, ServiceHealthProperties.class})
public class PropertiesConfig {
}
