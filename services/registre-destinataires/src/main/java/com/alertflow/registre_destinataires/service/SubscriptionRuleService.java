package com.alertflow.registre_destinataires.service;

import com.alertflow.registre_destinataires.dto.SubscriptionRuleDto;
import com.alertflow.registre_destinataires.entity.SubscriptionRule;
import com.alertflow.registre_destinataires.mapper.SubscriptionRuleMapper;
import com.alertflow.registre_destinataires.repository.SubscriptionRuleRepository;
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
public class SubscriptionRuleService {

    private final SubscriptionRuleRepository repository;
    private final SubscriptionRuleMapper mapper;
    private final DepartmentRepository departmentRepository;

    public List<SubscriptionRuleDto> findAll() {
        log.debug("Récupération de toutes les règles d'abonnement");
        return repository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public SubscriptionRuleDto findById(UUID id) {
        log.debug("Récupération de la règle d'abonnement : {}", id);
        SubscriptionRule rule = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Règle d'abonnement non trouvée avec l'ID : " + id));
        return mapper.toDto(rule);
    }

    public List<SubscriptionRuleDto> findByDepartment(UUID departmentId) {
        log.debug("Récupération des règles d'abonnement du département : {}", departmentId);
        return repository.findByDepartmentId(departmentId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public List<SubscriptionRuleDto> findActive() {
        log.debug("Récupération des règles d'abonnement actives");
        return repository.findByActiveTrue().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public List<SubscriptionRuleDto> findActiveRulesForAlert(UUID departmentId, String severity, String tier) {
        log.debug("Récupération des règles actives pour l'alerte : département={}, sévérité={}, tier={}", 
                departmentId, severity, tier);
        // Simulation : on va chercher toutes les règles actives du département
        // Ici, vous pouvez ajouter une logique plus complexe selon vos besoins
        return repository.findActiveRulesByDepartmentAndTier(departmentId, tier).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public SubscriptionRuleDto create(SubscriptionRuleDto dto) {
        log.info("Création d'une nouvelle règle d'abonnement");
        SubscriptionRule rule = mapper.toEntity(dto);
        rule.setCreatedAt(Instant.now());
        rule.setActive(dto.getActive() != null ? dto.getActive() : true);
        
        // Charger le département
        var department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Département non trouvé avec l'ID : " + dto.getDepartmentId()));
        rule.setDepartment(department);
        
        SubscriptionRule saved = repository.save(rule);
        return mapper.toDto(saved);
    }

    @Transactional
    public SubscriptionRuleDto update(UUID id, SubscriptionRuleDto dto) {
        log.info("Mise à jour de la règle d'abonnement : {}", id);
        SubscriptionRule existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Règle d'abonnement non trouvée avec l'ID : " + id));
        
        mapper.updateEntity(existing, dto);
        
        if (dto.getDepartmentId() != null) {
            var department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Département non trouvé avec l'ID : " + dto.getDepartmentId()));
            existing.setDepartment(department);
        }
        
        SubscriptionRule updated = repository.save(existing);
        return mapper.toDto(updated);
    }

    @Transactional
    public void delete(UUID id) {
        log.info("Suppression de la règle d'abonnement : {}", id);
        if (!repository.existsById(id)) {
            throw new RuntimeException("Règle d'abonnement non trouvée avec l'ID : " + id);
        }
        repository.deleteById(id);
    }
}