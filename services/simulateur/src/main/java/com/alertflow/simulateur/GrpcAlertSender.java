package com.alertflow.simulateur;

import com.omninetworks.alerting.v1.AlertIngestionGrpc;
import com.omninetworks.alerting.v1.AlertResponse;
import com.omninetworks.alerting.v1.AlertSubmission;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GrpcAlertSender {

    private static final Logger log = LoggerFactory.getLogger(GrpcAlertSender.class);

    private final ManagedChannel channel;
    private final AlertIngestionGrpc.AlertIngestionBlockingStub stub;

    public GrpcAlertSender(
        @Value("${simulateur.ingestion.grpc-host}") String host,
        @Value("${simulateur.ingestion.grpc-port}") int port
    ) {
        this.channel = ManagedChannelBuilder.forAddress(host, port)
            .usePlaintext()
            .build();
        this.stub = AlertIngestionGrpc.newBlockingStub(channel);
    }

    public void send(AlertSubmission alert) {
        try {
            AlertResponse response = stub.sendAlert(alert);
            log.info("[gRPC] Alerte envoyée ({}) -> id={}, status={}",
                alert.getTitle(), response.getAlertId(), response.getStatus());
        } catch (Exception e) {
            log.error("[gRPC] Échec de l'envoi de l'alerte '{}': {}", alert.getTitle(), e.getMessage());
        }
    }

    @PreDestroy
    public void shutdown() {
        channel.shutdownNow();
    }
}
