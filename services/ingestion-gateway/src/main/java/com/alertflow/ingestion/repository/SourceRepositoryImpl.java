package com.alertflow.ingestion.repository;

import com.alertflow.ingestion.entity.SourceJpaEntity;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
class SourceRepositoryImpl implements SourceRepository {
    private final JpaSourceRepository jpa;
    SourceRepositoryImpl(JpaSourceRepository jpa) { this.jpa = jpa; }

    @Override
    public Optional<String> findActiveTypeById(UUID sourceId) {
        return jpa.findByIdAndActiveTrue(sourceId).map(SourceJpaEntity::getType);
    }
}