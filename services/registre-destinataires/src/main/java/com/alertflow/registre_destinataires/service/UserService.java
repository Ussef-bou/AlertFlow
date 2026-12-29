    package com.alertflow.registre_destinataires.service;

    import com.alertflow.registre_destinataires.dto.UserDto;
    import com.alertflow.registre_destinataires.entity.Skill;
    import com.alertflow.registre_destinataires.entity.User;
    import com.alertflow.registre_destinataires.mapper.UserMapper;
    import com.alertflow.registre_destinataires.repository.UserRepository;
    import com.alertflow.registre_destinataires.repository.DepartmentRepository;
    import com.alertflow.registre_destinataires.repository.SkillRepository;
    import lombok.RequiredArgsConstructor;
    import lombok.extern.slf4j.Slf4j;
    import org.springframework.stereotype.Service;
    import org.springframework.transaction.annotation.Transactional;

    import java.time.Instant;
    import java.util.ArrayList;
    import java.util.List;
    import java.util.UUID;
    import java.util.stream.Collectors;

    @Service
    @RequiredArgsConstructor
    @Slf4j
    public class UserService {

        private final UserRepository repository;
        private final UserMapper mapper;
        private final DepartmentRepository departmentRepository;
        private final SkillRepository skillRepository;

        public List<UserDto> findAll() {
            log.debug("Récupération de tous les utilisateurs");
            return repository.findAll().stream()
                    .map(mapper::toDto)
                    .collect(Collectors.toList());
        }

        public UserDto findById(UUID id) {
            log.debug("Récupération de l'utilisateur : {}", id);
            User user = repository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + id));
            return mapper.toDto(user);
        }

        public UserDto findByEmail(String email) {
            log.debug("Récupération de l'utilisateur par email : {}", email);
            User user = repository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'email : " + email));
            return mapper.toDto(user);
        }

        public List<UserDto> findByDepartment(UUID departmentId) {
            log.debug("Récupération des utilisateurs du département : {}", departmentId);
            return repository.findByDepartmentId(departmentId).stream()
                    .map(mapper::toDto)
                    .collect(Collectors.toList());
        }

        public List<UserDto> findAvailableByDepartment(UUID departmentId) {
            log.debug("Récupération des utilisateurs disponibles du département : {}", departmentId);
            return repository.findAvailableUsersByDepartment(departmentId).stream()
                    .map(mapper::toDto)
                    .collect(Collectors.toList());
        }

        public List<UserDto> findBySkill(UUID skillId) {
            log.debug("Récupération des utilisateurs par compétence : {}", skillId);
            return repository.findUsersBySkillId(skillId).stream()
                    .map(mapper::toDto)
                    .collect(Collectors.toList());
        }

        @Transactional
        public UserDto create(UserDto dto) {
            log.info("Création d'un nouvel utilisateur : {}", dto.getEmail());
            User user = mapper.toEntity(dto);
            user.setCreatedAt(Instant.now());
            user.setAvailabilityStatus(dto.getAvailabilityStatus() != null ? dto.getAvailabilityStatus() : "AVAILABLE");

            // Charger le département
            var department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Département non trouvé avec l'ID : " + dto.getDepartmentId()));
            user.setDepartment(department);

            // Charger les compétences
            if (dto.getSkillIds() != null && !dto.getSkillIds().isEmpty()) {
                List<Skill> skills = skillRepository.findAllById(dto.getSkillIds());
                user.setSkills(skills);
            }

            User saved = repository.save(user);
            return mapper.toDto(saved);
        }

        @Transactional
        public UserDto update(UUID id, UserDto dto) {
            log.info("Mise à jour de l'utilisateur : {}", id);
            User existing = repository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + id));

            mapper.updateEntity(existing, dto);

            if (dto.getDepartmentId() != null) {
                var department = departmentRepository.findById(dto.getDepartmentId())
                        .orElseThrow(() -> new RuntimeException("Département non trouvé avec l'ID : " + dto.getDepartmentId()));
                existing.setDepartment(department);
            }

            // Mettre à jour les compétences
            if (dto.getSkillIds() != null) {
                List<Skill> skills = skillRepository.findAllById(dto.getSkillIds());
                existing.setSkills(skills);
            }

            User updated = repository.save(existing);
            return mapper.toDto(updated);
        }

        @Transactional
        public void delete(UUID id) {
            log.info("Suppression de l'utilisateur : {}", id);
            if (!repository.existsById(id)) {
                throw new RuntimeException("Utilisateur non trouvé avec l'ID : " + id);
            }
            repository.deleteById(id);
        }
    }