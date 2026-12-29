package com.alertflow.decision.repository;

import com.alertflow.decision.entity.SlaTimer;
import com.omninetworks.alerting.v1.Severity;
import com.omninetworks.alerting.v1.Tier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SlaTimerRepository
        extends JpaRepository<SlaTimer, UUID> {

    Optional<SlaTimer> findByTierAndSeverity(
            Tier tier,
            Severity severity
    );
}