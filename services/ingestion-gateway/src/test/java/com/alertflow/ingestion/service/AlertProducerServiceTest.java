package com.alertflow.ingestion.service;

import com.alertflow.ingestion.dto.AlertSubmissionDto;
import com.alertflow.ingestion.repository.AlertRepository;
import com.alertflow.ingestion.repository.DepartmentRepository;
import com.alertflow.ingestion.repository.SourceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlertProducerServiceTest {

    @Mock private KafkaTemplate<String, byte[]> kafkaTemplate;
    @Mock private AlertRepository alertRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private SourceRepository sourceRepository;

    @InjectMocks
    private AlertProducerService service;

    @Test
    void shouldSendAlertToKafkaAndSaveToDb() {
        // ARRANGE
        // On injecte la valeur de la propriété @Value
        ReflectionTestUtils.setField(service, "rawAlertsTopic", "alerts.received");

        UUID sourceId = UUID.randomUUID();
        AlertSubmissionDto dto = AlertSubmissionDto.builder()
                .sourceId(sourceId.toString())
                .department("IT")
                .title("CPU High")
                .description("Test")
                .rawMetrics(Map.of("cpu", "99"))
                .build();

        // On mocke les vérifications de la base
        when(sourceRepository.findActiveTypeById(sourceId)).thenReturn(Optional.of("MONITORING"));
        when(departmentRepository.findActiveIdByName("IT")).thenReturn(Optional.of(UUID.randomUUID()));

        // ACT
        AlertProducerService.AlertResult result = service.sendAlertToKafka(dto);

        // ASSERT
        assertNotNull(result);
        assertNotNull(result.getAlertId());
        
        // Vérifie qu'on a bien sauvegardé en base
        verify(alertRepository, times(1)).save(any());
        
        // Vérifie qu'on a bien envoyé à Kafka
        verify(kafkaTemplate, times(1)).send(eq("alerts.received"), anyString(), any(byte[].class));
    }

    @Test
    void shouldThrowExceptionWhenSourceIsUnknown() {
        // ARRANGE
        AlertSubmissionDto dto = AlertSubmissionDto.builder()
                .sourceId(UUID.randomUUID().toString())
                .department("IT")
                .title("Test")
                .build();

        when(sourceRepository.findActiveTypeById(any())).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(IllegalArgumentException.class, () -> service.sendAlertToKafka(dto));
    }
}