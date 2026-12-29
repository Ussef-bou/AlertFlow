package com.alertflow.registre_destinataires.controller;

import com.alertflow.registre_destinataires.dto.UserDto;
import com.alertflow.registre_destinataires.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<UserDto>> findAll() {
        log.info("GET /api/v1/users - Récupération de tous les utilisateurs");
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> findById(@PathVariable UUID id) {
        log.info("GET /api/v1/users/{} - Récupération d'un utilisateur", id);
        return ResponseEntity.ok(userService.findById(id));
    }

    @GetMapping("/email")
    public ResponseEntity<UserDto> findByEmail(@RequestParam String email) {
        log.info("GET /api/v1/users/email - Recherche par email : {}", email);
        return ResponseEntity.ok(userService.findByEmail(email));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<UserDto>> findByDepartment(@PathVariable UUID departmentId) {
        log.info("GET /api/v1/users/department/{} - Récupération des utilisateurs par département", departmentId);
        return ResponseEntity.ok(userService.findByDepartment(departmentId));
    }

    @GetMapping("/department/{departmentId}/available")
    public ResponseEntity<List<UserDto>> findAvailableByDepartment(@PathVariable UUID departmentId) {
        log.info("GET /api/v1/users/department/{}/available - Récupération des utilisateurs disponibles", departmentId);
        return ResponseEntity.ok(userService.findAvailableByDepartment(departmentId));
    }

    @GetMapping("/skill/{skillId}")
    public ResponseEntity<List<UserDto>> findBySkill(@PathVariable UUID skillId) {
        log.info("GET /api/v1/users/skill/{} - Récupération des utilisateurs par compétence", skillId);
        return ResponseEntity.ok(userService.findBySkill(skillId));
    }

    @PostMapping
    public ResponseEntity<UserDto> create(@Valid @RequestBody UserDto dto) {
        log.info("POST /api/v1/users - Création d'un utilisateur : {}", dto.getEmail());
        UserDto created = userService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> update(@PathVariable UUID id, @Valid @RequestBody UserDto dto) {
        log.info("PUT /api/v1/users/{} - Mise à jour d'un utilisateur", id);
        return ResponseEntity.ok(userService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        log.info("DELETE /api/v1/users/{} - Suppression d'un utilisateur", id);
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}