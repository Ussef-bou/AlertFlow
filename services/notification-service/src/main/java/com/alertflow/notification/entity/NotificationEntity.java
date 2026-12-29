package com.alertflow.notification.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "notification_id", unique = true, nullable = false)
    private String notificationId;

    @Column(name = "alert_id", nullable = false)
    private UUID alertId;

    @Column(name = "recipient_id")
    private UUID recipientId;

    @Column(nullable = false)
    private String channel;

    @Column(nullable = false)
    private String status;

    private String subject;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "max_retries", nullable = false)
    private Integer maxRetries = 3;

    @Column(name = "next_retry_at")
    private Instant nextRetryAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;


    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;


    @Column(name = "updated_at")
    private Instant updatedAt;

    public NotificationEntity(String notificationId, UUID alertId, UUID recipientId,
                              String channel, String subject, String message) {
        this.notificationId = notificationId;
        this.alertId = alertId;
        this.recipientId = recipientId;
        this.channel = channel;
        this.subject = subject;
        this.message = message;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        this.retryCount = 0;
        this.maxRetries = 3;
        this.status = "PENDING";
    }
}