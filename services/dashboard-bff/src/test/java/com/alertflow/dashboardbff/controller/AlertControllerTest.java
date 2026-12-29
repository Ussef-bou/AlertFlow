package com.alertflow.dashboardbff.controller;

import com.alertflow.dashboardbff.dto.AlertDetailsDto;
import com.alertflow.dashboardbff.dto.AlertDto;
import com.alertflow.dashboardbff.dto.PageResponseDto;
import com.alertflow.dashboardbff.service.AlertLifecycleService;
import com.alertflow.dashboardbff.service.AlertQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AlertController.class)
class AlertControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AlertQueryService alertQueryService;

    @MockBean
    private AlertLifecycleService alertLifecycleService;

    @Test
    void shouldFilterAlertsBySeverityAndDepartment() throws Exception {
        AlertDto alert = AlertDto.builder()
                .id(UUID.randomUUID())
                .title("CPU High")
                .severity("CRITICAL")
                .departmentName("IT")
                .status("ASSIGNED")
                .build();

        PageResponseDto<AlertDto> page = PageResponseDto.<AlertDto>builder()
                .content(List.of(alert))
                .totalElements(1L)
                .page(0)
                .size(10)
                .build();

        when(alertQueryService.listAlerts(eq("CPU"), eq("CRITICAL"), eq("IT"), any(), any(), any()))
                .thenReturn(page);

        mockMvc.perform(get("/api/dashboard/alerts")
                        .param("search", "CPU")
                        .param("severity", "CRITICAL")
                        .param("department", "IT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].severity").value("CRITICAL"))
                .andExpect(jsonPath("$.content[0].departmentName").value("IT"));
    }

    @Test
    void shouldAcknowledgeAlert() throws Exception {
        UUID alertId = UUID.randomUUID();
        AlertDetailsDto details = AlertDetailsDto.builder()
                .id(alertId)
                .title("Database Down")
                .status("ACKNOWLEDGED")
                .build();

        when(alertLifecycleService.acknowledge(eq(alertId), any())).thenReturn(details);

        mockMvc.perform(post("/api/dashboard/alerts/" + alertId + "/ack")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"operatorName\": \"Alice\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACKNOWLEDGED"));

        verify(alertLifecycleService).acknowledge(eq(alertId), any());
    }

    @Test
    void shouldResolveAlert() throws Exception {
        UUID alertId = UUID.randomUUID();
        AlertDetailsDto details = AlertDetailsDto.builder()
                .id(alertId)
                .title("Database Down")
                .status("RESOLVED")
                .build();

        when(alertLifecycleService.resolve(eq(alertId), any())).thenReturn(details);

        mockMvc.perform(post("/api/dashboard/alerts/" + alertId + "/resolve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"operatorName\": \"Alice\", \"note\": \"Restarted DB instance\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        verify(alertLifecycleService).resolve(eq(alertId), any());
    }
}