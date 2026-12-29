package com.alertflow.ingestion.dto;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class AlertDtoTest {

    @Test
    void shouldTestAlertSubmissionDto() {
        AlertSubmissionDto dto = AlertSubmissionDto.builder()
                .sourceId("src").department("IT").title("T").description("D")
                .rawMetrics(Map.of("k", "v")).alertId("a").correlationId("c")
                .build();

        assertEquals("src", dto.getSourceId());
        assertEquals("IT", dto.getDepartment());
        assertEquals("T", dto.getTitle());
        assertEquals("D", dto.getDescription());
        assertEquals("v", dto.getRawMetrics().get("k"));
        assertEquals("a", dto.getAlertId());
        assertEquals("c", dto.getCorrelationId());
        
        // Couvre equals() et hashCode()
        AlertSubmissionDto copy = AlertSubmissionDto.builder()
                .sourceId("src").department("IT").title("T").description("D")
                .rawMetrics(Map.of("k", "v")).alertId("a").correlationId("c")
                .build();
        assertEquals(dto, copy);
        assertEquals(dto.hashCode(), copy.hashCode());
    }

    @Test
    void shouldTestAlertResponseDto() {
        AlertResponseDto dto = AlertResponseDto.builder()
                .alertId("a").correlationId("c").status("S").receivedAt("R").message("M")
                .build();

        assertEquals("a", dto.getAlertId());
        assertEquals("c", dto.getCorrelationId());
        assertEquals("S", dto.getStatus());
        assertEquals("R", dto.getReceivedAt());
        assertEquals("M", dto.getMessage());
    }
}