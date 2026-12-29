package com.alertflow.registre_destinataires.service;

import com.alertflow.registre_destinataires.dto.SkillDto;
import com.alertflow.registre_destinataires.entity.Skill;
import com.alertflow.registre_destinataires.mapper.SkillMapper;
import com.alertflow.registre_destinataires.repository.SkillRepository;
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
public class SkillService {

    private final SkillRepository repository;
    private final SkillMapper mapper;

    public List<SkillDto> findAll() {
        log.debug("Récupération de toutes les compétences");
        return repository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public SkillDto findById(UUID id) {
        log.debug("Récupération de la compétence : {}", id);
        Skill skill = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compétence non trouvée avec l'ID : " + id));
        return mapper.toDto(skill);
    }

    public SkillDto findByName(String name) {
        log.debug("Récupération de la compétence par nom : {}", name);
        Skill skill = repository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Compétence non trouvée avec le nom : " + name));
        return mapper.toDto(skill);
    }

    @Transactional
    public SkillDto create(SkillDto dto) {
        log.info("Création d'une nouvelle compétence : {}", dto.getName());
        Skill skill = mapper.toEntity(dto);
        Skill saved = repository.save(skill);
        return mapper.toDto(saved);
    }

    @Transactional
    public SkillDto update(UUID id, SkillDto dto) {
        log.info("Mise à jour de la compétence : {}", id);
        Skill existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compétence non trouvée avec l'ID : " + id));
        mapper.updateEntity(existing, dto);
        Skill updated = repository.save(existing);
        return mapper.toDto(updated);
    }

    @Transactional
    public void delete(UUID id) {
        log.info("Suppression de la compétence : {}", id);
        if (!repository.existsById(id)) {
            throw new RuntimeException("Compétence non trouvée avec l'ID : " + id);
        }
        repository.deleteById(id);
    }
}