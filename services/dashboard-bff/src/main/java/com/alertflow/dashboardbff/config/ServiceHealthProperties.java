package com.alertflow.dashboardbff.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Which microservices to poll for /actuator/health, and under what display name.
 * Each target service must expose Spring Boot Actuator with
 * management.endpoints.web.exposure.include=health for this to work.
 */
@ConfigurationProperties(prefix = "alertflow.service-health")
@Data
public class ServiceHealthProperties {

    private List<Target> targets = new ArrayList<>();
    private long timeoutMs = 1500;

    @Data
    public static class Target {
        private String name;
        private String baseUrl;
    }
}
