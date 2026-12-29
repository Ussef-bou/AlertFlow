package com.alertflow.registre_destinataires.service;

import com.alertflow.registre_destinataires.dto.DepartmentDto;
import com.alertflow.registre_destinataires.entity.Department;
import com.alertflow.registre_destinataires.mapper.DepartmentMapper;
import com.alertflow.registre_destinataires.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DepartmentService {

    private final DepartmentRepository repository;
    private final DepartmentMapper mapper;

    public List<DepartmentDto> findAll() {
        log.debug("Récupération de tous les départements");
        return repository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public DepartmentDto findById(UUID id) {
        log.debug("Récupération du département : {}", id);
        Department department = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Département non trouvé avec l'ID : " + id));
        return mapper.toDto(department);
    }

    public DepartmentDto findByName(String name) {
        log.debug("Récupération du département par nom : {}", name);
        Department department = repository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Département non trouvé avec le nom : " + name));
        return mapper.toDto(department);
    }

    @Transactional
    public DepartmentDto create(DepartmentDto dto) {
        log.info("Création d'un nouveau département : {}", dto.getName());
        Department department = mapper.toEntity(dto);
        Department saved = repository.save(department);
        return mapper.toDto(saved);
    }

    @Transactional
    public DepartmentDto update(UUID id, DepartmentDto dto) {
        log.info("Mise à jour du département : {}", id);
        Department existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Département non trouvé avec l'ID : " + id));
        mapper.updateEntity(existing, dto);
        Department updated = repository.save(existing);
        return mapper.toDto(updated);
    }

    @Transactional
    public void delete(UUID id) {
        log.info("Suppression du département : {}", id);
        if (!repository.existsById(id)) {
            throw new RuntimeException("Département non trouvé avec l'ID : " + id);
        }
        repository.deleteById(id);
    }
}