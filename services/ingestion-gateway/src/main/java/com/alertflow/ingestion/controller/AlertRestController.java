package com.alertflow.ingestion.controller;

import com.alertflow.ingestion.dto.AlertSubmissionDto;
import com.alertflow.ingestion.dto.AlertResponseDto;
import com.alertflow.ingestion.service.AlertProducerService;
import com.alertflow.ingestion.service.AlertValidationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
@Slf4j
public class AlertRestController {

    private final AlertValidationService validationService;
    private final AlertProducerService producerService;

    @PostMapping
    public ResponseEntity<AlertResponseDto> submitAlert(@Valid @RequestBody AlertSubmissionDto submission) {
        log.info("Alerte reçue de la source : {}", submission.getSourceId());

        // 1. Validation
        validationService.validateNoClassificationFields(submission);

        // 2. Envoi à Kafka
        AlertProducerService.AlertResult result = producerService.sendAlertToKafka(submission);

        // 3. Construction de la réponse
        AlertResponseDto response = AlertResponseDto.builder()
                .alertId(result.getAlertId())
                .correlationId(result.getCorrelationId())
                .status("RECEIVED")
                .receivedAt(Instant.now().toString())
                .message("Alerte reçue avec succès")
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}