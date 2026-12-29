package com.alertflow.registre_destinataires.service;

import com.alertflow.registre_destinataires.dto.AutomationDto;
import com.alertflow.registre_destinataires.entity.Automation;
import com.alertflow.registre_destinataires.mapper.AutomationMapper;
import com.alertflow.registre_destinataires.repository.AutomationRepository;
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
public class AutomationService {

    private final AutomationRepository repository;
    private final AutomationMapper mapper;
    private final DepartmentRepository departmentRepository;

    public List<AutomationDto> findAll() {
        log.debug("Récupération de tous les automates");
        return repository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public AutomationDto findById(UUID id) {
        log.debug("Récupération de l'automate : {}", id);
        Automation automation = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Automate non trouvé avec l'ID : " + id));
        return mapper.toDto(automation);
    }

    public List<AutomationDto> findByDepartment(UUID departmentId) {
        log.debug("Récupération des automates du département : {}", departmentId);
        return repository.findByDepartmentId(departmentId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public List<AutomationDto> findActive() {
        log.debug("Récupération des automates actifs");
        return repository.findByActiveTrue().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public AutomationDto create(AutomationDto dto) {
        log.info("Création d'un nouvel automate : {}", dto.getName());
        Automation automation = mapper.toEntity(dto);
        automation.setCreatedAt(Instant.now());
        automation.setActive(dto.getActive() != null ? dto.getActive() : true);

        var department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Département non trouvé avec l'ID : " + dto.getDepartmentId()));
        automation.setDepartment(department);

        Automation saved = repository.save(automation);
        return mapper.toDto(saved);
    }

    @Transactional
    public AutomationDto update(UUID id, AutomationDto dto) {
        log.info("Mise à jour de l'automate : {}", id);
        Automation existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Automate non trouvé avec l'ID : " + id));

        mapper.updateEntity(existing, dto);

        if (dto.getDepartmentId() != null) {
            var department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Département non trouvé avec l'ID : " + dto.getDepartmentId()));
            existing.setDepartment(department);
        }

        Automation updated = repository.save(existing);
        return mapper.toDto(updated);
    }

    @Transactional
    public void delete(UUID id) {
        log.info("Suppression de l'automate : {}", id);
        if (!repository.existsById(id)) {
            throw new RuntimeException("Automate non trouvé avec l'ID : " + id);
        }
        repository.deleteById(id);
    }
}