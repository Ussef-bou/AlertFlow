package com.alertflow.registre_destinataires.controller;

import com.alertflow.registre_destinataires.dto.AutomationDto;
import com.alertflow.registre_destinataires.service.AutomationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/automations")
@RequiredArgsConstructor
@Slf4j
public class AutomationController {

    private final AutomationService automationService;

    @GetMapping
    public ResponseEntity<List<AutomationDto>> findAll() {
        log.info("GET /api/v1/automations - Récupération de tous les automates");
        return ResponseEntity.ok(automationService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AutomationDto> findById(@PathVariable UUID id) {
        log.info("GET /api/v1/automations/{} - Récupération d'un automate", id);
        return ResponseEntity.ok(automationService.findById(id));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<AutomationDto>> findByDepartment(@PathVariable UUID departmentId) {
        log.info("GET /api/v1/automations/department/{} - Récupération des automates par département", departmentId);
        return ResponseEntity.ok(automationService.findByDepartment(departmentId));
    }

    @GetMapping("/active")
    public ResponseEntity<List<AutomationDto>> findActive() {
        log.info("GET /api/v1/automations/active - Récupération des automates actifs");
        return ResponseEntity.ok(automationService.findActive());
    }

    @PostMapping
    public ResponseEntity<AutomationDto> create(@Valid @RequestBody AutomationDto dto) {
        log.info("POST /api/v1/automations - Création d'un automate : {}", dto.getName());
        AutomationDto created = automationService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AutomationDto> update(@PathVariable UUID id, @Valid @RequestBody AutomationDto dto) {
        log.info("PUT /api/v1/automations/{} - Mise à jour d'un automate", id);
        return ResponseEntity.ok(automationService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("DELETE /api/v1/automations/{} - Suppression d'un automate", id);
        automationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}