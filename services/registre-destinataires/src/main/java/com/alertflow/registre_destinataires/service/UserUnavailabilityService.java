package com.alertflow.registre_destinataires.service;

import com.alertflow.registre_destinataires.dto.UserUnavailabilityDto;
import com.alertflow.registre_destinataires.entity.UserUnavailability;
import com.alertflow.registre_destinataires.mapper.UserUnavailabilityMapper;
import com.alertflow.registre_destinataires.repository.UserUnavailabilityRepository;
import com.alertflow.registre_destinataires.repository.UserRepository;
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
public class UserUnavailabilityService {

    private final UserUnavailabilityRepository repository;
    private final UserUnavailabilityMapper mapper;
    private final UserRepository userRepository;

    public List<UserUnavailabilityDto> findAll() {
        log.debug("Récupération de toutes les absences");
        return repository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public UserUnavailabilityDto findById(UUID id) {
        log.debug("Récupération de l'absence : {}", id);
        UserUnavailability unavailability = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Absence non trouvée avec l'ID : " + id));
        return mapper.toDto(unavailability);
    }

    public List<UserUnavailabilityDto> findByUser(UUID userId) {
        log.debug("Récupération des absences de l'utilisateur : {}", userId);
        return repository.findByUserId(userId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public List<UserUnavailabilityDto> findActiveByUser(UUID userId) {
        log.debug("Récupération des absences actives de l'utilisateur : {}", userId);
        Instant now = Instant.now();
        return repository.findActiveByUserId(userId, now).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public List<UUID> findUnavailableUserIds() {
        log.debug("Récupération des utilisateurs indisponibles");
        Instant now = Instant.now();
        return repository.findUnavailableUserIds(now);
    }

    @Transactional
    public UserUnavailabilityDto create(UserUnavailabilityDto dto) {
        log.info("Création d'une nouvelle absence");
        UserUnavailability unavailability = mapper.toEntity(dto);
        unavailability.setCreatedAt(Instant.now());
        
        // Charger l'utilisateur
        var user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + dto.getUserId()));
        unavailability.setUser(user);
        
        UserUnavailability saved = repository.save(unavailability);
        return mapper.toDto(saved);
    }

    @Transactional
    public UserUnavailabilityDto update(UUID id, UserUnavailabilityDto dto) {
        log.info("Mise à jour de l'absence : {}", id);
        UserUnavailability existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Absence non trouvée avec l'ID : " + id));
        
        mapper.updateEntity(existing, dto);
        
        if (dto.getUserId() != null) {
            var user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + dto.getUserId()));
            existing.setUser(user);
        }
        
        UserUnavailability updated = repository.save(existing);
        return mapper.toDto(updated);
    }

    @Transactional
    public void delete(UUID id) {
        log.info("Suppression de l'absence : {}", id);
        if (!repository.existsById(id)) {
            throw new RuntimeException("Absence non trouvée avec l'ID : " + id);
        }
        repository.deleteById(id);
    }
}