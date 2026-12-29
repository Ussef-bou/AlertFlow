package com.alertflow.registre_destinataires.service;

import com.alertflow.registre_destinataires.dto.DestinationResolverRequest;
import com.alertflow.registre_destinataires.dto.DestinationResolverResponse;
import com.alertflow.registre_destinataires.entity.User;

import org.springframework.transaction.annotation.Transactional;
import com.alertflow.registre_destinataires.entity.Department;
import com.alertflow.registre_destinataires.repository.DepartmentRepository;
import com.alertflow.registre_destinataires.repository.OnCallRepository;
import com.alertflow.registre_destinataires.repository.UserRepository;
import com.alertflow.registre_destinataires.repository.SkillRepository;
import com.alertflow.registre_destinataires.repository.UserUnavailabilityRepository;
import com.alertflow.registre_destinataires.exception.DestinationNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DestinationResolverService {

    private final UserRepository userRepository;
    private final OnCallRepository onCallRepository;
    private final UserUnavailabilityRepository unavailabilityRepository;
    private final DepartmentRepository departmentRepository;
    private final SkillRepository skillRepository;

    public DestinationResolverResponse resolveDestination(
            DestinationResolverRequest request
    ) {

        log.info(
                "Résolution du destinataire - département={}, niveau={}, compétence={}",
                request.getDepartment(),
                request.getEscalationLevel(),
                request.getRequiredSkill()
        );

        Instant now = Instant.now();

        // 1. Résolution du département par son nom
        Department department = departmentRepository
                .findByName(request.getDepartment())
                .orElseThrow(() ->
                        new DestinationNotFoundException(
                                "Department not found: " + request.getDepartment()
                        )
                );

        UUID departmentId = department.getId();

        // 2. Recherche du membre d'astreinte
        var onCallOpt =
                onCallRepository.findActiveOnCallByDepartmentAndLevel(
                        departmentId,
                        request.getEscalationLevel(),
                        now
                );

        if (onCallOpt.isEmpty()) {

            log.warn(
                    "Aucun membre d'astreinte trouvé pour département={} niveau={}",
                    request.getDepartment(),
                    request.getEscalationLevel()
            );

            return DestinationResolverResponse.builder()
                    .availableUserIds(List.of())
                    .build();
        }

        User onCallUser = onCallOpt.get().getUser();

        // 3. Vérification disponibilité
        boolean isAvailable = isUserAvailable(
                onCallUser.getId(),
                now,
                request.isIgnoreUnavailability()
        );

        if (!isAvailable) {

            log.info(
                    "Utilisateur {} indisponible, recherche d'un fallback",
                    onCallUser.getId()
            );

            List<UUID> fallbackUsers =
                    findAvailableUsersInDepartment(
                            departmentId,
                            request.getRequiredSkill(),
                            now,
                            request.isIgnoreUnavailability()
                    );

            return DestinationResolverResponse.builder()
                    .availableUserIds(fallbackUsers)
                    .build();
        }

        // 4. Destinataire principal trouvé
        return DestinationResolverResponse.builder()
                .userId(onCallUser.getId())
                .userFullName(onCallUser.getFullName())
                .userEmail(onCallUser.getEmail())
                .availableUserIds(List.of(onCallUser.getId()))
                .build();
    }
    private boolean isUserAvailable(
            UUID userId,
            Instant now,
            boolean ignoreUnavailability
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new DestinationNotFoundException(
                                "User not found: " + userId
                        )
                );

        // Toujours respecter le statut opérationnel
        if ("UNAVAILABLE".equals(user.getAvailabilityStatus())
                || "ON_LEAVE".equals(user.getAvailabilityStatus())) {

            log.debug(
                    "Utilisateur {} indisponible - statut={}",
                    userId,
                    user.getAvailabilityStatus()
            );

            return false;
        }

        // Les absences planifiées peuvent être ignorées
        if (!ignoreUnavailability) {

            List<UUID> unavailableUsers =
                    unavailabilityRepository.findUnavailableUserIds(now);

            if (unavailableUsers.contains(userId)) {

                log.debug(
                        "Utilisateur {} indisponible - absence planifiée",
                        userId
                );

                return false;
            }
        }

        return true;
    }
    private List<UUID> findAvailableUsersInDepartment(
            UUID departmentId,
            String requiredSkill,
            Instant now,
            boolean ignoreUnavailability
    ) {

        List<User> availableUsers;

        // ---------------------------------------------------------
        // 1. Recherche par compétence si une compétence est demandée
        // ---------------------------------------------------------

        if (requiredSkill != null && !requiredSkill.isBlank()) {

            availableUsers =
                    userRepository.findAvailableUsersByDepartmentAndSkill(
                            departmentId,
                            requiredSkill
                    );

        } else {

            // Pas de compétence spécifique
            availableUsers =
                    userRepository.findAvailableUsersByDepartment(
                            departmentId
                    );
        }

        // ---------------------------------------------------------
        // 2. Respect des absences planifiées
        // ---------------------------------------------------------

        if (ignoreUnavailability) {

            return availableUsers.stream()
                    .map(User::getId)
                    .toList();
        }

        List<UUID> unavailableIds =
                unavailabilityRepository.findUnavailableUserIds(now);

        return availableUsers.stream()
                .filter(user -> !unavailableIds.contains(user.getId()))
                .map(User::getId)
                .toList();
    }
}