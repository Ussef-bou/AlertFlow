package com.alertflow.enrichment.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaDepartmentRepository
        extends JpaRepository<DepartmentEntity, UUID> {

    Optional<DepartmentEntity> findByNameAndActiveTrue(String name);
}