package com.alertflow.dashboardbff.repository;

import com.alertflow.dashboardbff.entity.AlertAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AlertAssignmentRepository extends JpaRepository<AlertAssignment, UUID> {

    List<AlertAssignment> findByAlertIdOrderByAssignedAtAsc(UUID alertId);

    Optional<AlertAssignment> findTopByAlertIdOrderByAssignedAtDesc(UUID alertId);
}
