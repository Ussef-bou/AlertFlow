package com.alertflow.ingestion.controller;

import com.alertflow.ingestion.service.AlertProducerService;
import com.alertflow.ingestion.service.AlertValidationService;
import com.omninetworks.alerting.v1.AlertSubmission;
import com.omninetworks.alerting.v1.AlertResponse;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlertGrpcControllerTest {

    @Mock private AlertValidationService validationService;
    @Mock private AlertProducerService producerService;
    @Mock private StreamObserver<AlertResponse> responseObserver;

    @InjectMocks
    private AlertGrpcController controller;

    @Test
    void shouldReceiveGrpcAlertAndReturnReceivedStatus() {
        // ARRANGE
        AlertSubmission request = AlertSubmission.newBuilder()
                .setSourceId("550e8400-e29b-41d4-a716-446655440000")
                .setDepartment("IT")
                .setTitle("Test gRPC")
                .build();

        AlertProducerService.AlertResult mockResult = AlertProducerService.AlertResult.builder()
                .alertId("alert-123")
                .correlationId("corr-456")
                .build();

        when(producerService.sendAlertToKafka(any())).thenReturn(mockResult);

        // ACT
        controller.sendAlert(request, responseObserver);

        // ASSERT
        ArgumentCaptor<AlertResponse> captor = ArgumentCaptor.forClass(AlertResponse.class);
        verify(responseObserver).onNext(captor.capture());
        verify(responseObserver).onCompleted();

        AlertResponse response = captor.getValue();
        assertEquals("RECEIVED", response.getStatus());
        assertEquals("alert-123", response.getAlertId());
    }
}