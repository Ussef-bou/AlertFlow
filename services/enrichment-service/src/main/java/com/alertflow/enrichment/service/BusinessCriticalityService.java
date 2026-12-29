package com.alertflow.enrichment.service;

import java.util.UUID;

public interface BusinessCriticalityService {

    double getCriticality(UUID departmentId);
}