package com.alertflow.registre_destinataires.controller;

import com.alertflow.registre_destinataires.dto.SkillDto;
import com.alertflow.registre_destinataires.service.SkillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/skills")
@RequiredArgsConstructor
@Slf4j
public class SkillController {

    private final SkillService skillService;

    @GetMapping
    public ResponseEntity<List<SkillDto>> findAll() {
        log.info("GET /api/v1/skills - Récupération de toutes les compétences");
        return ResponseEntity.ok(skillService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SkillDto> findById(@PathVariable UUID id) {
        log.info("GET /api/v1/skills/{} - Récupération d'une compétence", id);
        return ResponseEntity.ok(skillService.findById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<SkillDto> findByName(@RequestParam String name) {
        log.info("GET /api/v1/skills/search - Recherche par nom : {}", name);
        return ResponseEntity.ok(skillService.findByName(name));
    }

    @PostMapping
    public ResponseEntity<SkillDto> create(@Valid @RequestBody SkillDto dto) {
        log.info("POST /api/v1/skills - Création d'une compétence : {}", dto.getName());
        SkillDto created = skillService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SkillDto> update(@PathVariable UUID id, @Valid @RequestBody SkillDto dto) {
        log.info("PUT /api/v1/skills/{} - Mise à jour d'une compétence", id);
        return ResponseEntity.ok(skillService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("DELETE /api/v1/skills/{} - Suppression d'une compétence", id);
        skillService.delete(id);
        return ResponseEntity.noContent().build();
    }
}