package com.alertflow.enrichment.service;

import com.alertflow.enrichment.repository.BusinessCriticalityRepository;
import com.alertflow.enrichment.domain.business.BusinessCriticalityRule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;
@Service
@RequiredArgsConstructor
public class BusinessCriticalityServiceImpl
        implements BusinessCriticalityService {

    private final BusinessCriticalityRepository repository;

    @Override
    public double getCriticality(UUID departmentId) {

        return repository
                .findByDepartmentId(departmentId)
                .map(BusinessCriticalityRule::criticalityScore)
                .orElse(0.0);
    }
}