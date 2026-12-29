package com.alertflow.simulateur;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.alertflow.simulateur.model.*;

@Component
public class RestAlertSender {

    private static final Logger log = LoggerFactory.getLogger(RestAlertSender.class);

    private final RestClient restClient;

    public RestAlertSender(@Value("${simulateur.ingestion.rest-base-url}") String baseUrl) {
        this.restClient = RestClient.create(baseUrl);
    }

    public void send(AlertSubmissionDto alert) {
        try {
            String response = restClient.post()
                .uri("/api/v1/alerts")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body(alert)
                .retrieve()
                .body(String.class);
            log.info("[REST] Alerte envoyée ({}) -> réponse : {}", alert.title(), response);
        } catch (Exception e) {
            log.error("[REST] Échec de l'envoi de l'alerte '{}': {}", alert.title(), e.getMessage());
        }
    }
}
