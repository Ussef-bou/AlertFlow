    package com.alertflow.registre_destinataires.entity;

    import jakarta.persistence.*;
    import lombok.AllArgsConstructor;
    import lombok.Builder;
    import lombok.Data;
    import lombok.NoArgsConstructor;

    import java.time.Instant;
    import java.util.ArrayList;
    import java.util.List;
    import java.util.UUID;

    @Entity
    @Table(name = "users")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public class User {

        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        private UUID id;

        @Column(name = "full_name", nullable = false, length = 150)
        private String fullName;

        @Column(nullable = false, unique = true, length = 150)
        private String email;

        @Column(nullable = false, length = 30)
        private String role;

        @Column(name = "availability_status", nullable = false, length = 20)
        private String availabilityStatus;

        @Column(name = "created_at", nullable = false, updatable = false)
        private Instant createdAt;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "department_id", nullable = false)
        private Department department;

        @ManyToMany
        @JoinTable(
            name = "user_skills",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
        )
        private List<Skill> skills = new ArrayList<>();
    }