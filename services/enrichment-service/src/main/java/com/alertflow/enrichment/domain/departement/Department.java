package com.alertflow.enrichment.domain.department;

import java.util.UUID;

public record Department(
        UUID id,
        String name,
        boolean active
) {
}