package com.alertflow.dashboardbff.controller;

import com.alertflow.dashboardbff.dto.AlertActionRequestDto;
import com.alertflow.dashboardbff.dto.AlertDetailsDto;
import com.alertflow.dashboardbff.dto.AlertDto;
import com.alertflow.dashboardbff.dto.PageResponseDto;
import com.alertflow.dashboardbff.dto.ReassignRequestDto;
import com.alertflow.dashboardbff.service.AlertLifecycleService;
import com.alertflow.dashboardbff.service.AlertQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/dashboard/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertQueryService alertQueryService;
    private final AlertLifecycleService alertLifecycleService;

    /**
     * Alerts table - GET /api/dashboard/alerts?search=&severity=CRITICAL&department=IT
     * &status=ACTIVE&unassigned=true&page=0&size=25&sort=receivedAt,desc
     */
    @GetMapping
    public PageResponseDto<AlertDto> listAlerts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean unassigned,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size,
            @RequestParam(defaultValue = "receivedAt,desc") String sort
    ) {
        String[] sortParts = sort.split(",");
        Sort.Direction direction = sortParts.length > 1 && sortParts[1].equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, sortParts[0]));

        return alertQueryService.listAlerts(search, severity, department, status, unassigned, pageRequest);
    }

    /** Unassigned Alerts view (mockup section 15) - business case, not an error state. */
    @GetMapping("/unassigned")
    public List<AlertDto> listUnassigned() {
        return alertQueryService.listUnassigned();
    }

    /** Alert Details page: classification, decision, SLA, assignments, notifications, timeline. */
    @GetMapping("/{id}")
    public AlertDetailsDto getAlertDetails(
            @PathVariable UUID id,
            @RequestParam(required = false) UUID viewerId,
            @RequestParam(required = false) String viewerName
    ) {
        if (viewerId != null) {
            alertLifecycleService.recordView(id, viewerId, viewerName);
        }
        return alertQueryService.getAlertDetails(id);
    }

    /** Acknowledge an alert - transitions to ACKNOWLEDGED state. */
    @PostMapping("/{id}/ack")
    public AlertDetailsDto acknowledgeAlert(
            @PathVariable UUID id,
            @RequestBody(required = false) AlertActionRequestDto request
    ) {
        return alertLifecycleService.acknowledge(id, request);
    }

    /** Start working on an alert - transitions to IN_PROGRESS state. */
    @PostMapping("/{id}/start")
    public AlertDetailsDto startWork(
            @PathVariable UUID id,
            @RequestBody(required = false) AlertActionRequestDto request
    ) {
        return alertLifecycleService.startWork(id, request);
    }

    /** Resolve an incident - transitions to RESOLVED state with resolution note. */
    @PostMapping("/{id}/resolve")
    public AlertDetailsDto resolveAlert(
            @PathVariable UUID id,
            @RequestBody AlertActionRequestDto request
    ) {
        return alertLifecycleService.resolve(id, request);
    }

    /** Close an incident after verification - transitions to CLOSED state. */
    @PostMapping("/{id}/close")
    public AlertDetailsDto closeAlert(
            @PathVariable UUID id,
            @RequestBody(required = false) AlertActionRequestDto request
    ) {
        return alertLifecycleService.close(id, request);
    }

    /** Reassign an alert to another operator. */
    @PostMapping("/{id}/reassign")
    public AlertDetailsDto reassignAlert(
            @PathVariable UUID id,
            @RequestBody ReassignRequestDto request
    ) {
        return alertLifecycleService.reassign(id, request);
    }
}
