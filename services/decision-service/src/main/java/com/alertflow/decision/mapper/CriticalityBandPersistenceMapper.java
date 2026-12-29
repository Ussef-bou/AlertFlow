package com.alertflow.decision.mapper;

import com.alertflow.decision.model.CriticalityBand;
import com.alertflow.decision.entity.CriticalityBandEntity;
import com.omninetworks.alerting.v1.CriticalityLevel;
import org.springframework.stereotype.Component;

@Component
public class CriticalityBandPersistenceMapper {

    public CriticalityBand toDomain(
            CriticalityBandEntity entity
    ) {
        return new CriticalityBand(
                entity.getId(),
                CriticalityLevel.valueOf(entity.getLabel()),
                entity.getMinValue(),
                entity.getMaxValue()
        );
    }
}