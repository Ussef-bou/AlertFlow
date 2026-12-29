package com.alertflow.enrichment.repository;

import com.alertflow.enrichment.entity.AlertHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.UUID;
public interface AlertHistoryRepository extends JpaRepository<AlertHistoryEntity, UUID> {
    long countByDepartmentIdAndReceivedAtAfter(UUID departmentId, Instant since);
    long countByDepartmentIdAndCorrelationId(UUID departmentId, UUID correlationId);
    long countBySourceIdAndTitleAndDescription(UUID sourceId, String title, String description);
}