package com.alertflow.ingestion.controller;

import com.alertflow.ingestion.dto.AlertSubmissionDto;
import com.alertflow.ingestion.service.AlertProducerService;
import com.alertflow.ingestion.service.AlertValidationService;
import com.omninetworks.alerting.v1.AlertIngestionGrpc;
import com.omninetworks.alerting.v1.AlertSubmission;
import com.omninetworks.alerting.v1.AlertResponse;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.time.Instant;
import java.util.UUID;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class AlertGrpcController extends AlertIngestionGrpc.AlertIngestionImplBase {

    private final AlertValidationService validationService;
    private final AlertProducerService producerService;

    @Override
    public void sendAlert(AlertSubmission request, StreamObserver<AlertResponse> responseObserver) {
        log.info("Alerte gRPC reçue de la source : {}", request.getSourceId());

        try {
            // 1. Conversion Protobuf → DTO (pour validation)
            AlertSubmissionDto dto = AlertSubmissionDto.builder()
                    .sourceId(request.getSourceId())
                    .department(request.getDepartment())
                    .title(request.getTitle())
                    .description(request.getDescription())
                    .rawMetrics(request.getRawMetricsMap())
                    .alertId(request.getAlertId())
                    .correlationId(request.getCorrelationId())
                    .build();

            // 2. Validation (AL-90 : rejeter toute classification envoyée)
            validationService.validateNoClassificationFields(dto);

            // 3. Envoi à Kafka via le service producer
            AlertProducerService.AlertResult result =
                    producerService.sendAlertToKafka(dto);
            String alertId = result.getAlertId();

            // 4. Construction de la réponse gRPC
            AlertResponse response = AlertResponse.newBuilder()
                    .setAlertId(alertId)
                    .setCorrelationId(result.getCorrelationId())
                    .setStatus("RECEIVED")
                    .setReceivedAt(Instant.now().toString())
                    .setMessage("Alerte reçue avec succès")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            log.info("Alerte gRPC {} traitée avec succès", alertId);

        } catch (IllegalArgumentException e) {
            log.warn("Erreur de validation gRPC : {}", e.getMessage());

            AlertResponse errorResponse = AlertResponse.newBuilder()
                    .setAlertId("")
                    .setCorrelationId("")
                    .setStatus("REJECTED")
                    .setReceivedAt(Instant.now().toString())
                    .setMessage("Erreur de validation : " + e.getMessage())
                    .build();

            responseObserver.onNext(errorResponse);
            responseObserver.onCompleted();

        } catch (Exception e) {
            log.error("Erreur interne lors du traitement gRPC : {}", e.getMessage());

            AlertResponse errorResponse = AlertResponse.newBuilder()
                    .setAlertId("")
                    .setCorrelationId("")
                    .setStatus("ERROR")
                    .setReceivedAt(Instant.now().toString())
                    .setMessage("Erreur interne : " + e.getMessage())
                    .build();

            responseObserver.onNext(errorResponse);
            responseObserver.onCompleted();
        }
    }


    @Override
    public StreamObserver<AlertSubmission> streamAlerts(StreamObserver<AlertResponse> responseObserver) {
        return new StreamObserver<>() {
            @Override
            public void onNext(AlertSubmission request) {

                sendAlert(request, responseObserver);
            }

            @Override
            public void onError(Throwable t) {
                log.error("Erreur dans le flux gRPC : {}", t.getMessage());
            }

            @Override
            public void onCompleted() {
                log.info("Flux gRPC terminé");
                responseObserver.onCompleted();
            }
        };
    }
}