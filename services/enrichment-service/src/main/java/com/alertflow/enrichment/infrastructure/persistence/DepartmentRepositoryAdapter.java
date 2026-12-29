package com.alertflow.enrichment.infrastructure.persistence;

import com.alertflow.enrichment.domain.department.Department;
import com.alertflow.enrichment.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DepartmentRepositoryAdapter
        implements DepartmentRepository {

    private final JpaDepartmentRepository jpaRepository;

    @Override
    public Optional<Department> findByName(String name) {

        return jpaRepository
                .findByNameAndActiveTrue(name)
                .map(this::toDomain);
    }

    private Department toDomain(DepartmentEntity entity) {

        return new Department(
                entity.getId(),
                entity.getName(),
                entity.isActive()
        );
    }
}