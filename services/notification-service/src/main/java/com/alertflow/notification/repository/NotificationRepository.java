package com.alertflow.notification.repository;

import com.alertflow.notification.entity.NotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<NotificationEntity, UUID> {

    Optional<NotificationEntity> findByNotificationId(String notificationId);

    boolean existsByNotificationId(String notificationId);

    @Modifying
    @Transactional
    @Query("UPDATE NotificationEntity n SET n.status = :status, n.failureReason = :reason, n.updatedAt = CURRENT_TIMESTAMP WHERE n.notificationId = :notificationId")
    void updateStatusByNotificationId(
            @Param("notificationId") String notificationId,
            @Param("status") String status,
            @Param("reason") String reason
    );
}