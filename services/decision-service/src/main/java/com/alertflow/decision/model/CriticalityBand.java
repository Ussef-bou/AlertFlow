package com.alertflow.decision.model;

import com.omninetworks.alerting.v1.CriticalityLevel;

import java.math.BigDecimal;
import java.util.UUID;

public record CriticalityBand(
        UUID id,
        CriticalityLevel level,
        BigDecimal minValue,
        BigDecimal maxValue
) {
}