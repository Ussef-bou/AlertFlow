package com.alertflow.dashboardbff.controller;

import com.alertflow.dashboardbff.dto.KafkaLagDto;
import com.alertflow.dashboardbff.dto.ServiceStatusDto;
import com.alertflow.dashboardbff.service.KafkaMonitoringService;
import com.alertflow.dashboardbff.service.ServiceHealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Backs the "/system" page: microservice health + Kafka consumer lag. */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class SystemController {

    private final ServiceHealthService serviceHealthService;
    private final KafkaMonitoringService kafkaMonitoringService;

    @GetMapping("/services")
    public List<ServiceStatusDto> getServices() {
        return serviceHealthService.getServiceStatuses();
    }

    @GetMapping("/kafka")
    public List<KafkaLagDto> getKafkaLag() {
        return kafkaMonitoringService.getLagReport();
    }
}
