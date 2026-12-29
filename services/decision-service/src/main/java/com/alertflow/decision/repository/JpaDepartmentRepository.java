package com.alertflow.decision.repository;

import com.alertflow.decision.entity.DepartmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaDepartmentRepository
        extends JpaRepository<DepartmentEntity, UUID> {

    Optional<DepartmentEntity>
    findByNameAndActiveTrue(String name);
}