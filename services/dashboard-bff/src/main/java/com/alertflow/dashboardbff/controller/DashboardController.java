package com.alertflow.dashboardbff.controller;

import com.alertflow.dashboardbff.dto.AlertDto;
import com.alertflow.dashboardbff.dto.DashboardSummaryDto;
import com.alertflow.dashboardbff.dto.DepartmentStatsDto;
import com.alertflow.dashboardbff.service.AlertQueryService;
import com.alertflow.dashboardbff.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final AlertQueryService alertQueryService;

    /** Overview page KPIs - see mockup section "Page 1 - Overview". */
    @GetMapping("/summary")
    public DashboardSummaryDto getSummary() {
        return dashboardService.getSummary();
    }

    /** "Alerts by department" chart on the Overview page. */
    @GetMapping("/departments")
    public List<DepartmentStatsDto> getDepartmentStats() {
        return dashboardService.getDepartmentStats();
    }

    /** Alerts currently breaching their SLA - powers the SLA widget on the Overview page. */
    @GetMapping("/sla")
    public List<AlertDto> getSlaBreached() {
        return alertQueryService.listSlaBreached();
    }
}
