package com.alertflow.decision.repository;

import com.alertflow.decision.entity.AlertEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AlertEventRepository extends JpaRepository<AlertEventEntity, UUID> {
    List<AlertEventEntity> findByAlertIdOrderByOccurredAtAsc(UUID alertId);
}
