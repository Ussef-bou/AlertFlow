package com.alertflow.decision.repository;

import com.alertflow.decision.entity.AlertAssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AlertAssignmentRepository extends JpaRepository<AlertAssignmentEntity, UUID> {
    List<AlertAssignmentEntity> findByAlertIdOrderByAssignedAtAsc(UUID alertId);
    Optional<AlertAssignmentEntity> findTopByAlertIdOrderByAssignedAtDesc(UUID alertId);
}