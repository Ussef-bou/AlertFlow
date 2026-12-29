package com.alertflow.ingestion.repository;

import com.alertflow.ingestion.entity.DepartmentJpaEntity;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
class DepartmentRepositoryImpl implements DepartmentRepository {
    private final JpaDepartmentRepository jpa;
    DepartmentRepositoryImpl(JpaDepartmentRepository jpa) { this.jpa = jpa; }

    @Override
    public Optional<UUID> findActiveIdByName(String name) {
        return jpa.findByNameAndActiveTrue(name).map(DepartmentJpaEntity::getId);
    }
}