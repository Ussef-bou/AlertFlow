package com.alertflow.ingestion.repository;

import java.util.Optional;
import java.util.UUID;

public interface DepartmentRepository {
    Optional<UUID> findActiveIdByName(String name);
}