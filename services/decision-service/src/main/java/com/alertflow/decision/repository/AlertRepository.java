package com.alertflow.decision.repository;

import com.alertflow.decision.entity.AlertEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface AlertRepository extends JpaRepository<AlertEntity, UUID> {

    @Query("SELECT a FROM AlertEntity a WHERE a.status IN ('ASSIGNED', 'NOTIFIED', 'ESCALATED') AND a.slaDurationSeconds IS NOT NULL AND a.slaDurationSeconds > 0")
    List<AlertEntity> findActiveAlertsWithSla();
}