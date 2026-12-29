package com.alertflow.registre_destinataires.service;

import com.alertflow.registre_destinataires.dto.OnCallDto;
import com.alertflow.registre_destinataires.entity.OnCall;
import com.alertflow.registre_destinataires.mapper.OnCallMapper;
import com.alertflow.registre_destinataires.repository.OnCallRepository;
import com.alertflow.registre_destinataires.repository.UserRepository;
import com.alertflow.registre_destinataires.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OnCallService {

    private final OnCallRepository repository;
    private final OnCallMapper mapper;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    public List<OnCallDto> findAll() {
        log.debug("Récupération de tous les plannings d'astreinte");
        return repository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public OnCallDto findById(UUID id) {
        log.debug("Récupération du planning d'astreinte : {}", id);
        OnCall onCall = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Planning d'astreinte non trouvé avec l'ID : " + id));
        return mapper.toDto(onCall);
    }

    public List<OnCallDto> findByUser(UUID userId) {
        log.debug("Récupération des plannings d'astreinte de l'utilisateur : {}", userId);
        return repository.findByUserId(userId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public OnCallDto findActiveOnCall(UUID departmentId, Integer level) {
        log.debug("Récupération du planning d'astreinte actif : département={}, niveau={}", departmentId, level);
        Instant now = Instant.now();
        return repository.findActiveOnCallByDepartmentAndLevel(departmentId, level, now)
                .map(mapper::toDto)
                .orElse(null);
    }

    public List<OnCallDto> findActiveOnCalls(UUID departmentId) {
        log.debug("Récupération des plannings d'astreinte actifs pour le département : {}", departmentId);
        Instant now = Instant.now();
        return repository.findActiveOnCallsByDepartment(departmentId, now).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public OnCallDto create(OnCallDto dto) {
        log.info("Création d'un nouveau planning d'astreinte");
        OnCall onCall = mapper.toEntity(dto);
        onCall.setCreatedAt(Instant.now());
        
        // Charger l'utilisateur
        var user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + dto.getUserId()));
        onCall.setUser(user);
        
        // Charger le département
        var department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Département non trouvé avec l'ID : " + dto.getDepartmentId()));
        onCall.setDepartment(department);
        
        OnCall saved = repository.save(onCall);
        return mapper.toDto(saved);
    }

    @Transactional
    public OnCallDto update(UUID id, OnCallDto dto) {
        log.info("Mise à jour du planning d'astreinte : {}", id);
        OnCall existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Planning d'astreinte non trouvé avec l'ID : " + id));
        
        mapper.updateEntity(existing, dto);
        
        if (dto.getUserId() != null) {
            var user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + dto.getUserId()));
            existing.setUser(user);
        }
        
        if (dto.getDepartmentId() != null) {
            var department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Département non trouvé avec l'ID : " + dto.getDepartmentId()));
            existing.setDepartment(department);
        }
        
        OnCall updated = repository.save(existing);
        return mapper.toDto(updated);
    }

    @Transactional
    public void delete(UUID id) {
        log.info("Suppression du planning d'astreinte : {}", id);
        if (!repository.existsById(id)) {
            throw new RuntimeException("Planning d'astreinte non trouvé avec l'ID : " + id);
        }
        repository.deleteById(id);
    }
}