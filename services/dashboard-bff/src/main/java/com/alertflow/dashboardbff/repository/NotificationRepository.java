package com.alertflow.dashboardbff.repository;

import com.alertflow.dashboardbff.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    List<Notification> findByAlertIdOrderByCreatedAtAsc(UUID alertId);
}
