package com.alertflow.enrichment.orchestrator;

import com.alertflow.enrichment.mapper.AlertProtoMapper;
import com.alertflow.enrichment.model.EnrichmentResult;
import com.alertflow.enrichment.model.RawAlert;
import com.alertflow.enrichment.entity.AlertHistoryEntity;
import com.alertflow.enrichment.repository.DepartmentRepository;
import com.alertflow.enrichment.repository.AlertHistoryRepository;
import com.alertflow.enrichment.service.*;
import com.omninetworks.alerting.v1.Alert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class EnrichmentOrchestrator {

    private final DepartmentRepository departmentRepository;


    private final MetricSeverityAnalyzer metricSeverityAnalyzer;
    private final KeywordScoreCalculator keywordScoreCalculator;
    private final BusinessCriticalityService businessCriticalityService;
    private final SourceReliabilityService sourceReliabilityService;
    private final HistoricalFrequencyService historicalFrequencyService;
    private final CorrelationService correlationService;
    private final DuplicateDetectionService duplicateDetectionService;
    private final AlertHistoryRepository alertHistoryRepository;

    public Alert enrich(RawAlert rawAlert) {

        log.info(
                "Enrichissement de l'alerte : {}",
                rawAlert.alertId()
        );

        UUID departmentId =
                resolveDepartmentId(rawAlert.department());

        // 1. Analyse des métriques
        MetricSeverityAnalyzer.MetricAnalysisResult metricAnalysis =
                metricSeverityAnalyzer.analyze(
                        rawAlert.rawMetrics(),
                        departmentId
                );

        // 2. Score des mots-clés
        double keywordScore =
                keywordScoreCalculator.calculate(
                        rawAlert.title(),
                        rawAlert.description(),
                        departmentId
                );

        // 3. Criticité métier
        double businessCriticality =
                businessCriticalityService.getCriticality(
                        departmentId
                );

        // 4. Fiabilité de la source
        double sourceReliability =
                sourceReliabilityService.getReliability(
                        rawAlert.sourceId()
                );

        // 5. Fréquence historique
        int historicalFrequency =
                historicalFrequencyService.calculate(
                        departmentId
                );

        // 6. Corrélation
        int correlationCount =
                correlationService.calculate(
                        departmentId,
                        rawAlert.correlationId()
                );

        // 7. Détection de doublon
        DuplicateDetectionService.DuplicateResult duplicateResult =
                duplicateDetectionService.detect(
                        rawAlert.sourceId(),
                        rawAlert.title(),
                        rawAlert.description()
                );

        // 8. Résultat d'enrichissement
        EnrichmentResult enrichmentResult =
                new EnrichmentResult(
                        businessCriticality,
                        sourceReliability,
                        historicalFrequency,
                        correlationCount,
                        duplicateResult.duplicate(),
                        duplicateResult.count(),
                        metricAnalysis.severity(),
                        keywordScore
                );
        UUID alertUuid = UUID.fromString(rawAlert.alertId());

        AlertHistoryEntity entity = alertHistoryRepository.findById(alertUuid)
                .orElseThrow(() -> new IllegalStateException(
                        "Alerte introuvable en base pour enrichissement : " + alertUuid));

        entity.setBusinessCriticality(businessCriticality);
        entity.setSourceReliabilitySnapshot(sourceReliability);
        entity.setHistoricalFrequency24h(historicalFrequency);
        entity.setCorrelationCount(correlationCount);
        entity.setIsDuplicate(duplicateResult.duplicate());
        entity.setDuplicateCount(duplicateResult.count());
        entity.setMetricsSeverity(metricAnalysis.severity());
        entity.setKeywordScore(keywordScore);
        entity.setStatus("ENRICHED");
        entity.setUpdatedAt(Instant.now());
        alertHistoryRepository.save(entity);
        // 9. Construction de l'alerte enrichie
        return AlertProtoMapper.toEnrichedAlert(
                rawAlert,
                enrichmentResult
        );
    }

    private UUID resolveDepartmentId(String departmentName) {

        return departmentRepository
                .findByName(departmentName)
                .map(com.alertflow.enrichment.domain.department.Department::id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Unknown or inactive department: "
                                        + departmentName
                        )
                );
    }
}