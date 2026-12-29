package com.alertflow.decision.repository;

import com.alertflow.decision.entity.CriticalityBandEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface JpaCriticalityBandRepository
        extends JpaRepository<CriticalityBandEntity, UUID> {

    @Query("""
            SELECT b
            FROM CriticalityBandEntity b
            WHERE :score BETWEEN b.minValue AND b.maxValue
            """)
    Optional<CriticalityBandEntity> findByScore(
            @Param("score") BigDecimal score
    );
}