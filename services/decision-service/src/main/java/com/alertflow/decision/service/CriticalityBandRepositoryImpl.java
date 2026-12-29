package com.alertflow.decision.service;

import com.alertflow.decision.model.CriticalityBand;
import com.alertflow.decision.mapper.CriticalityBandPersistenceMapper;
import com.alertflow.decision.repository.JpaCriticalityBandRepository;
import com.alertflow.decision.repository.CriticalityBandRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public class CriticalityBandRepositoryImpl
        implements CriticalityBandRepository {

    private final JpaCriticalityBandRepository jpaRepository;
    private final CriticalityBandPersistenceMapper mapper;

    public CriticalityBandRepositoryImpl(
            JpaCriticalityBandRepository jpaRepository,
            CriticalityBandPersistenceMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<CriticalityBand> findByScore(
            BigDecimal score
    ) {
        return jpaRepository
                .findByScore(score)
                .map(mapper::toDomain);
    }
}