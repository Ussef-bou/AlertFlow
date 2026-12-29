package com.alertflow.registre_destinataires.controller;

import com.alertflow.registre_destinataires.dto.SourceDto;
import com.alertflow.registre_destinataires.service.SourceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sources")
@RequiredArgsConstructor
@Slf4j
public class SourceController {

    private final SourceService sourceService;

    @GetMapping
    public ResponseEntity<List<SourceDto>> findAll() {
        log.info("GET /api/v1/sources - Récupération de toutes les sources");
        return ResponseEntity.ok(sourceService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SourceDto> findById(@PathVariable UUID id) {
        log.info("GET /api/v1/sources/{} - Récupération d'une source", id);
        return ResponseEntity.ok(sourceService.findById(id));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<SourceDto>> findByDepartment(@PathVariable UUID departmentId) {
        log.info("GET /api/v1/sources/department/{} - Récupération des sources par département", departmentId);
        return ResponseEntity.ok(sourceService.findByDepartment(departmentId));
    }

    @GetMapping("/active")
    public ResponseEntity<List<SourceDto>> findActive() {
        log.info("GET /api/v1/sources/active - Récupération des sources actives");
        return ResponseEntity.ok(sourceService.findActive());
    }

    @PostMapping
    public ResponseEntity<SourceDto> create(@Valid @RequestBody SourceDto dto) {
        log.info("POST /api/v1/sources - Création d'une source : {}", dto.getName());
        SourceDto created = sourceService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SourceDto> update(@PathVariable UUID id, @Valid @RequestBody SourceDto dto) {
        log.info("PUT /api/v1/sources/{} - Mise à jour d'une source", id);
        return ResponseEntity.ok(sourceService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("DELETE /api/v1/sources/{} - Suppression d'une source", id);
        sourceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}