package com.alertflow.registre_destinataires.controller;

import com.alertflow.registre_destinataires.dto.UserUnavailabilityDto;
import com.alertflow.registre_destinataires.service.UserUnavailabilityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/unavailability")
@RequiredArgsConstructor
@Slf4j
public class UserUnavailabilityController {

    private final UserUnavailabilityService unavailabilityService;

    @GetMapping
    public ResponseEntity<List<UserUnavailabilityDto>> findAll() {
        log.info("GET /api/v1/unavailability - Récupération de toutes les absences");
        return ResponseEntity.ok(unavailabilityService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserUnavailabilityDto> findById(@PathVariable UUID id) {
        log.info("GET /api/v1/unavailability/{} - Récupération d'une absence", id);
        return ResponseEntity.ok(unavailabilityService.findById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserUnavailabilityDto>> findByUser(@PathVariable UUID userId) {
        log.info("GET /api/v1/unavailability/user/{} - Récupération des absences d'un utilisateur", userId);
        return ResponseEntity.ok(unavailabilityService.findByUser(userId));
    }

    @GetMapping("/user/{userId}/active")
    public ResponseEntity<List<UserUnavailabilityDto>> findActiveByUser(@PathVariable UUID userId) {
        log.info("GET /api/v1/unavailability/user/{}/active - Récupération des absences actives", userId);
        return ResponseEntity.ok(unavailabilityService.findActiveByUser(userId));
    }

    @GetMapping("/unavailable")
    public ResponseEntity<List<UUID>> findUnavailableUserIds() {
        log.info("GET /api/v1/unavailability/unavailable - Récupération des utilisateurs indisponibles");
        return ResponseEntity.ok(unavailabilityService.findUnavailableUserIds());
    }

    @PostMapping
    public ResponseEntity<UserUnavailabilityDto> create(@Valid @RequestBody UserUnavailabilityDto dto) {
        log.info("POST /api/v1/unavailability - Création d'une absence");
        UserUnavailabilityDto created = unavailabilityService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserUnavailabilityDto> update(@PathVariable UUID id, @Valid @RequestBody UserUnavailabilityDto dto) {
        log.info("PUT /api/v1/unavailability/{} - Mise à jour d'une absence", id);
        return ResponseEntity.ok(unavailabilityService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("DELETE /api/v1/unavailability/{} - Suppression d'une absence", id);
        unavailabilityService.delete(id);
        return ResponseEntity.noContent().build();
    }
}