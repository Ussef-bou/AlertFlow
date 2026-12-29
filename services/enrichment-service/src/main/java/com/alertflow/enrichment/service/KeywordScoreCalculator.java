package com.alertflow.enrichment.service;

import java.util.UUID;

public interface KeywordScoreCalculator {

    double calculate(String title, String description, UUID departmentId);
}