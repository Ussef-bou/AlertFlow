    package com.alertflow.registre_destinataires.service;

    import com.alertflow.registre_destinataires.dto.SourceDto;
    import com.alertflow.registre_destinataires.entity.Source;
    import com.alertflow.registre_destinataires.mapper.SourceMapper;
    import com.alertflow.registre_destinataires.repository.SourceRepository;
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
    public class SourceService {

        private final SourceRepository repository;
        private final SourceMapper mapper;
        private final DepartmentRepository departmentRepository;

        public List<SourceDto> findAll() {
            log.debug("Récupération de toutes les sources");
            return repository.findAll().stream()
                    .map(mapper::toDto)
                    .collect(Collectors.toList());
        }

        public SourceDto findById(UUID id) {
            log.debug("Récupération de la source : {}", id);
            Source source = repository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Source non trouvée avec l'ID : " + id));
            return mapper.toDto(source);
        }

        public List<SourceDto> findByDepartment(UUID departmentId) {
            log.debug("Récupération des sources pour le département : {}", departmentId);
            return repository.findByDepartmentId(departmentId).stream()
                    .map(mapper::toDto)
                    .collect(Collectors.toList());
        }

        public List<SourceDto> findActive() {
            log.debug("Récupération des sources actives");
            return repository.findByActiveTrue().stream()
                    .map(mapper::toDto)
                    .collect(Collectors.toList());
        }

        @Transactional
        public SourceDto create(SourceDto dto) {
            log.info("Création d'une nouvelle source : {}", dto.getName());
            Source source = mapper.toEntity(dto);
            source.setCreatedAt(Instant.now());
            source.setActive(dto.getActive() != null ? dto.getActive() : true);

            // Charger le département
            var department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Département non trouvé avec l'ID : " + dto.getDepartmentId()));
            source.setDepartment(department);

            Source saved = repository.save(source);
            return mapper.toDto(saved);
        }

        @Transactional
        public SourceDto update(UUID id, SourceDto dto) {
            log.info("Mise à jour de la source : {}", id);
            Source existing = repository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Source non trouvée avec l'ID : " + id));

            mapper.updateEntity(existing, dto);

            if (dto.getDepartmentId() != null) {
                var department = departmentRepository.findById(dto.getDepartmentId())
                        .orElseThrow(() -> new RuntimeException("Département non trouvé avec l'ID : " + dto.getDepartmentId()));
                existing.setDepartment(department);
            }

            Source updated = repository.save(existing);
            return mapper.toDto(updated);
        }

        @Transactional
        public void delete(UUID id) {
            log.info("Suppression de la source : {}", id);
            if (!repository.existsById(id)) {
                throw new RuntimeException("Source non trouvée avec l'ID : " + id);
            }
            repository.deleteById(id);
        }
    }