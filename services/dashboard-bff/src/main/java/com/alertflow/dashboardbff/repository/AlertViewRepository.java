package com.alertflow.dashboardbff.repository;

import com.alertflow.dashboardbff.entity.AlertView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AlertViewRepository extends JpaRepository<AlertView, UUID> {
    List<AlertView> findByAlertIdOrderByViewedAtAsc(UUID alertId);
}
