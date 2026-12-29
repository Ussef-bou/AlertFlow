package com.alertflow.enrichment.domain.keyword;

import java.util.UUID;
public record KeywordRule(
        UUID id,
        String keyword,
        double score,
        UUID departmentId,
        boolean active
) {
}