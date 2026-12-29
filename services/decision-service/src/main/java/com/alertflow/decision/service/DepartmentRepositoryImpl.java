package com.alertflow.decision.service;

import com.alertflow.decision.repository.JpaDepartmentRepository;
import com.alertflow.decision.repository.DepartmentRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class DepartmentRepositoryImpl
        implements DepartmentRepository {

    private final JpaDepartmentRepository jpaRepository;

    public DepartmentRepositoryImpl(
            JpaDepartmentRepository jpaRepository
    ) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<UUID> findActiveIdByName(
            String departmentName
    ) {
        return jpaRepository
                .findByNameAndActiveTrue(departmentName)
                .map(entity -> entity.getId());
    }
}