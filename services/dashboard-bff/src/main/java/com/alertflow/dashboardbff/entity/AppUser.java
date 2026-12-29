package com.alertflow.dashboardbff.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * Mapped to the "users" table. Named AppUser to avoid clashing with the
 * reserved SQL keyword USER / java.security.Principal naming confusion.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
public class AppUser {

    @Id
    private UUID id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(nullable = false)
    private String role;

    @Column(name = "availability_status", nullable = false)
    private String availabilityStatus;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
