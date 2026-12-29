package com.alertflow.decision.repository;

import com.alertflow.decision.model.CriticalityBand;

import java.util.Optional;

public interface CriticalityBandRepository {

    Optional<CriticalityBand> findByScore(
            java.math.BigDecimal score
    );
}