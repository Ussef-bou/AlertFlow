package com.alertflow.dashboardbff.service;

import com.alertflow.dashboardbff.dto.DashboardSummaryDto;
import com.alertflow.dashboardbff.dto.DepartmentStatsDto;
import com.alertflow.dashboardbff.repository.AlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private static final List<String> ACTIVE_STATUSES = List.of(
            "RECEIVED", "VALIDATED", "ENRICHED", "CLASSIFIED", "ASSIGNED",
            "NOTIFIED", "ACKNOWLEDGED", "IN_PROGRESS", "ESCALATED"
    );

    private static final List<String> RESOLVED_STATUSES = List.of("RESOLVED", "CLOSED");

    private final AlertRepository alertRepository;

    public DashboardSummaryDto getSummary() {
        return DashboardSummaryDto.builder()
                .totalAlerts(alertRepository.count())
                .criticalAlerts(alertRepository.countBySeverity("CRITICAL"))
                .majorAlerts(alertRepository.countBySeverity("MAJOR"))
                .minorAlerts(alertRepository.countBySeverity("MINOR"))
                .infoAlerts(alertRepository.countBySeverity("INFO"))
                .activeAlerts(alertRepository.countByStatusIn(ACTIVE_STATUSES))
                .resolvedAlerts(alertRepository.countByStatusIn(RESOLVED_STATUSES))
                .slaBreached(alertRepository.findSlaBreached().size())
                .unassignedAlerts(alertRepository.countUnassigned())
                .build();
    }

    public List<DepartmentStatsDto> getDepartmentStats() {
        return alertRepository.countByDepartment().stream()
                .map(p -> DepartmentStatsDto.builder()
                        .departmentName(p.getDepartmentName())
                        .alertCount(p.getAlertCount())
                        .build())
                .toList();
    }
}
