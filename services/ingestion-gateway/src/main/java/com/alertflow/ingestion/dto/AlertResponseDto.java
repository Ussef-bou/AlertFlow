package com.alertflow.ingestion.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AlertResponseDto {
    private String alertId;
    private String correlationId;
    private String status;
    private String receivedAt;
    private String message;
}