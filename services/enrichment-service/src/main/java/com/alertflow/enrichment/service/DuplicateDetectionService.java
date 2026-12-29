package com.alertflow.enrichment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DuplicateDetectionService {

    private final HistoricalAlertDataProvider dataProvider;

    public DuplicateResult detect(
            String sourceId,
            String title,
            String description
    ) {

        UUID sourceUuid;

        try {
            sourceUuid = UUID.fromString(sourceId);
        } catch (IllegalArgumentException | NullPointerException e) {
            return new DuplicateResult(false, 0);
        }

        int duplicateCount =
                (int) dataProvider.countDuplicates(
                        sourceUuid,
                        title,
                        description
                );

        return new DuplicateResult(
                duplicateCount > 0,
                duplicateCount
        );
    }

    public record DuplicateResult(
            boolean duplicate,
            int count
    ) {
    }
}