package com.alertflow.enrichment.service;

import com.alertflow.enrichment.entity.Source;
import com.alertflow.enrichment.repository.SourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SourceReliabilityServiceImpl
        implements SourceReliabilityService {

    private final SourceRepository sourceRepository;

    @Override
    public double getReliability(String sourceId) {

        UUID id;

        try {
            id = UUID.fromString(sourceId);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "source_id invalide : " + sourceId
            );
        }

        Source source = sourceRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Source inconnue ou inactive : " + sourceId
                        )
                );

        return source.getReliabilityScore().doubleValue();
    }
}