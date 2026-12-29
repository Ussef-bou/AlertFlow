package com.alertflow.ingestion.repository;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.alertflow.ingestion.entity.DepartmentJpaEntity;

import java.util.Optional;
import java.util.UUID;

interface JpaDepartmentRepository extends JpaRepository<DepartmentJpaEntity, UUID> {
    Optional<DepartmentJpaEntity> findByNameAndActiveTrue(String name);
}