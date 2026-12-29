package com.alertflow.dashboardbff;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Dashboard BFF (Backend-For-Frontend) for AlertFlow.
 *
 * This service is intentionally READ-ONLY against the shared AlertFlow schema.
 * It never writes to alerts / alert_assignments / notifications / classification_results:
 * those tables are owned by ingestion, enrichment, classification, decision, dispatch
 * and notification-service respectively. The BFF only aggregates and reshapes data
 * for the React dashboard, and bridges Kafka -> WebSocket for real-time updates.
 */
@SpringBootApplication
@EnableScheduling
public class DashboardBffApplication {

    public static void main(String[] args) {
        SpringApplication.run(DashboardBffApplication.class, args);
    }
}
