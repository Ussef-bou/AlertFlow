package com.alertflow.registre_destinataires.controller;

import com.alertflow.registre_destinataires.dto.DepartmentDto;
import com.alertflow.registre_destinataires.service.DepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
@Slf4j
public class DepartmentController {

    private final DepartmentService departmentService;

    @GetMapping
    public ResponseEntity<List<DepartmentDto>> findAll() {
        log.info("GET /api/v1/departments - Récupération de tous les départements");
        return ResponseEntity.ok(departmentService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentDto> findById(@PathVariable UUID id) {
        log.info("GET /api/v1/departments/{} - Récupération d'un département", id);
        return ResponseEntity.ok(departmentService.findById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<DepartmentDto> findByName(@RequestParam String name) {
        log.info("GET /api/v1/departments/search - Recherche par nom : {}", name);
        return ResponseEntity.ok(departmentService.findByName(name));
    }

    @PostMapping
    public ResponseEntity<DepartmentDto> create(@Valid @RequestBody DepartmentDto dto) {
        log.info("POST /api/v1/departments - Création d'un département : {}", dto.getName());
        DepartmentDto created = departmentService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DepartmentDto> update(@PathVariable UUID id, @Valid @RequestBody DepartmentDto dto) {
        log.info("PUT /api/v1/departments/{} - Mise à jour d'un département", id);
        return ResponseEntity.ok(departmentService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("DELETE /api/v1/departments/{} - Suppression d'un département", id);
        departmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}