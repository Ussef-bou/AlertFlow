package com.alertflow.enrichment.repository;

import com.alertflow.enrichment.entity.Source;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SourceRepository
        extends JpaRepository<Source, UUID> {

    Optional<Source> findByIdAndActiveTrue(UUID id);
}