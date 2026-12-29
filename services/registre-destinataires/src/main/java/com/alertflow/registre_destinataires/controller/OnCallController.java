package com.alertflow.registre_destinataires.controller;

import com.alertflow.registre_destinataires.dto.OnCallDto;
import com.alertflow.registre_destinataires.service.OnCallService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/on-call")
@RequiredArgsConstructor
@Slf4j
public class OnCallController {

    private final OnCallService onCallService;

    @GetMapping
    public ResponseEntity<List<OnCallDto>> findAll() {
        log.info("GET /api/v1/on-call - Récupération de tous les plannings d'astreinte");
        return ResponseEntity.ok(onCallService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OnCallDto> findById(@PathVariable UUID id) {
        log.info("GET /api/v1/on-call/{} - Récupération d'un planning d'astreinte", id);
        return ResponseEntity.ok(onCallService.findById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OnCallDto>> findByUser(@PathVariable UUID userId) {
        log.info("GET /api/v1/on-call/user/{} - Récupération des plannings d'un utilisateur", userId);
        return ResponseEntity.ok(onCallService.findByUser(userId));
    }

    @GetMapping("/department/{departmentId}/active")
    public ResponseEntity<List<OnCallDto>> findActiveOnCalls(@PathVariable UUID departmentId) {
        log.info("GET /api/v1/on-call/department/{}/active - Récupération des plannings actifs", departmentId);
        return ResponseEntity.ok(onCallService.findActiveOnCalls(departmentId));
    }

    @GetMapping("/department/{departmentId}/level/{level}")
    public ResponseEntity<OnCallDto> findActiveOnCall(
            @PathVariable UUID departmentId,
            @PathVariable Integer level) {
        log.info("GET /api/v1/on-call/department/{}/level/{} - Récupération du planning actif", departmentId, level);
        OnCallDto result = onCallService.findActiveOnCall(departmentId, level);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<OnCallDto> create(@Valid @RequestBody OnCallDto dto) {
        log.info("POST /api/v1/on-call - Création d'un planning d'astreinte");
        OnCallDto created = onCallService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OnCallDto> update(@PathVariable UUID id, @Valid @RequestBody OnCallDto dto) {
        log.info("PUT /api/v1/on-call/{} - Mise à jour d'un planning d'astreinte", id);
        return ResponseEntity.ok(onCallService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("DELETE /api/v1/on-call/{} - Suppression d'un planning d'astreinte", id);
        onCallService.delete(id);
        return ResponseEntity.noContent().build();
    }
}