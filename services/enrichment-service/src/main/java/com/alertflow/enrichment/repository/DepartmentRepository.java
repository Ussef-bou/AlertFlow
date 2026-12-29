package com.alertflow.enrichment.repository;

import com.alertflow.enrichment.domain.department.Department;

import java.util.Optional;

public interface DepartmentRepository {

    Optional<Department> findByName(String name);
}