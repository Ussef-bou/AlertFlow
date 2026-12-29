    package com.alertflow.ingestion.dto;

    import jakarta.validation.constraints.NotBlank;
    import lombok.Data;
    import lombok.Builder;
    import java.util.Map;
    @Data
    @Builder
    public class AlertSubmissionDto {

        @NotBlank(message = "sourceId is required")
        private String sourceId;

        @NotBlank(message = "department is required")
        private String department;

        @NotBlank(message = "title is required")
        private String title;

        private String description;

        private Map<String, String> rawMetrics;

        private String alertId;

        private String correlationId;
    }