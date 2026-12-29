package com.alertflow.registre_destinataires.controller;

import com.alertflow.registre_destinataires.dto.SubscriptionRuleDto;
import com.alertflow.registre_destinataires.service.SubscriptionRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/subscription-rules")
@RequiredArgsConstructor
@Slf4j
public class SubscriptionRuleController {

    private final SubscriptionRuleService subscriptionRuleService;

    @GetMapping
    public ResponseEntity<List<SubscriptionRuleDto>> findAll() {
        log.info("GET /api/v1/subscription-rules - Récupération de toutes les règles");
        return ResponseEntity.ok(subscriptionRuleService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionRuleDto> findById(@PathVariable UUID id) {
        log.info("GET /api/v1/subscription-rules/{} - Récupération d'une règle", id);
        return ResponseEntity.ok(subscriptionRuleService.findById(id));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<SubscriptionRuleDto>> findByDepartment(@PathVariable UUID departmentId) {
        log.info("GET /api/v1/subscription-rules/department/{} - Récupération des règles par département", departmentId);
        return ResponseEntity.ok(subscriptionRuleService.findByDepartment(departmentId));
    }

    @GetMapping("/active")
    public ResponseEntity<List<SubscriptionRuleDto>> findActive() {
        log.info("GET /api/v1/subscription-rules/active - Récupération des règles actives");
        return ResponseEntity.ok(subscriptionRuleService.findActive());
    }

    @GetMapping("/resolve")
    public ResponseEntity<List<SubscriptionRuleDto>> resolveRules(
            @RequestParam UUID departmentId,
            @RequestParam String severity,
            @RequestParam String tier) {
        log.info("GET /api/v1/subscription-rules/resolve - Résolution des règles pour l'alerte");
        return ResponseEntity.ok(subscriptionRuleService.findActiveRulesForAlert(departmentId, severity, tier));
    }

    @PostMapping
    public ResponseEntity<SubscriptionRuleDto> create(@Valid @RequestBody SubscriptionRuleDto dto) {
        log.info("POST /api/v1/subscription-rules - Création d'une règle");
        SubscriptionRuleDto created = subscriptionRuleService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SubscriptionRuleDto> update(@PathVariable UUID id, @Valid @RequestBody SubscriptionRuleDto dto) {
        log.info("PUT /api/v1/subscription-rules/{} - Mise à jour d'une règle", id);
        return ResponseEntity.ok(subscriptionRuleService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("DELETE /api/v1/subscription-rules/{} - Suppression d'une règle", id);
        subscriptionRuleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}