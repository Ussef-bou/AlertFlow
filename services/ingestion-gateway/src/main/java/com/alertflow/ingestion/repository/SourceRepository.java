package com.alertflow.ingestion.repository;

import java.util.Optional;
import java.util.UUID;

public interface SourceRepository {
    Optional<String> findActiveTypeById(UUID sourceId);
}