package com.alertflow.dashboardbff.service;

import com.alertflow.dashboardbff.config.ServiceHealthProperties;
import com.alertflow.dashboardbff.dto.ServiceStatusDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Polls each AlertFlow microservice's Spring Boot Actuator /actuator/health endpoint.
 * Requires spring-boot-starter-actuator + management.endpoints.web.exposure.include=health
 * on each target service (ingestion, enrichment, classification, decision, dispatch,
 * notification, registre-destinataires). If a service doesn't expose actuator yet,
 * it will simply show as DOWN with the connection error as errorMessage - not a bug in
 * the BFF, just a missing dependency on that service.
 */
@Service
@RequiredArgsConstructor
public class ServiceHealthService {

    private final WebClient healthCheckWebClient;
    private final ServiceHealthProperties properties;

    public List<ServiceStatusDto> getServiceStatuses() {
        return properties.getTargets().stream()
                .map(this::checkHealth)
                .toList();
    }

    private ServiceStatusDto checkHealth(ServiceHealthProperties.Target target) {
        long start = System.currentTimeMillis();
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> body = healthCheckWebClient.get()
                    .uri(target.getBaseUrl() + "/actuator/health")
                    .retrieve()
                    .bodyToMono(Map.class)
                    .timeout(Duration.ofMillis(properties.getTimeoutMs()))
                    .onErrorResume(ex -> Mono.empty())
                    .block();

            long elapsed = System.currentTimeMillis() - start;

            if (body == null) {
                return ServiceStatusDto.builder()
                        .serviceName(target.getName())
                        .status("DOWN")
                        .responseTimeMs(elapsed)
                        .errorMessage("No response / timeout after " + properties.getTimeoutMs() + "ms")
                        .build();
            }

            String status = String.valueOf(body.getOrDefault("status", "UNKNOWN"));
            return ServiceStatusDto.builder()
                    .serviceName(target.getName())
                    .status(status)
                    .responseTimeMs(elapsed)
                    .errorMessage(null)
                    .build();

        } catch (Exception e) {
            long elapsed = System.currentTimeMillis() - start;
            return ServiceStatusDto.builder()
                    .serviceName(target.getName())
                    .status("DOWN")
                    .responseTimeMs(elapsed)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }
}
