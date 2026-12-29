package com.alertflow.ingestion.repository;

import com.alertflow.ingestion.entity.SourceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface JpaSourceRepository extends JpaRepository<SourceJpaEntity, UUID> {
    Optional<SourceJpaEntity> findByIdAndActiveTrue(UUID id);
}