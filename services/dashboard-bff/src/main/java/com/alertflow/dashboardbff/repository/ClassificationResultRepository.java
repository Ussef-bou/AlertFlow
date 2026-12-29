package com.alertflow.dashboardbff.repository;

import com.alertflow.dashboardbff.entity.ClassificationResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClassificationResultRepository extends JpaRepository<ClassificationResult, UUID> {

    List<ClassificationResult> findByAlertIdOrderByCreatedAtAsc(UUID alertId);

    Optional<ClassificationResult> findFirstByAlertIdOrderByCreatedAtDesc(UUID alertId);
}
