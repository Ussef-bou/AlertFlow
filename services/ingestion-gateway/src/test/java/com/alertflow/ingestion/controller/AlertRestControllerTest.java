package com.alertflow.ingestion.controller;

import com.alertflow.ingestion.dto.AlertSubmissionDto;
import com.alertflow.ingestion.service.AlertProducerService;
import com.alertflow.ingestion.service.AlertValidationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AlertRestController.class)
class AlertRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AlertValidationService validationService;

    @MockBean
    private AlertProducerService producerService;

    @Test
    void shouldReturn201WhenAlertIsValid() throws Exception {
        AlertSubmissionDto dto = AlertSubmissionDto.builder()
                .sourceId("550e8400-e29b-41d4-a716-446655440000")
                .department("IT")
                .title("CPU High")
                .rawMetrics(new HashMap<>())
                .build();

        when(producerService.sendAlertToKafka(any())).thenReturn(
                AlertProducerService.AlertResult.builder()
                        .alertId("alert-123")
                        .correlationId("corr-456")
                        .build()
        );

        mockMvc.perform(post("/api/v1/alerts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.alertId").value("alert-123"))
                .andExpect(jsonPath("$.status").value("RECEIVED"));
    }
}