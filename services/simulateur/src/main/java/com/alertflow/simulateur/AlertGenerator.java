package com.alertflow.simulateur;

import com.alertflow.simulateur.model.GeneratedAlert;
import com.alertflow.simulateur.resolver.SourceIdResolver;
import com.omninetworks.alerting.v1.AlertSubmission;
import org.springframework.stereotype.Component;

@Component
public class AlertGenerator {

    private final SourceIdResolver sourceIdResolver;

    public AlertGenerator(SourceIdResolver sourceIdResolver) {
        this.sourceIdResolver = sourceIdResolver;
    }

    public AlertSubmissionDto toDto(GeneratedAlert alert) {

        String resolvedSourceId =
                sourceIdResolver.resolve(alert.sourceId()).toString();

        return new AlertSubmissionDto(
                resolvedSourceId,
                alert.department(),
                alert.title(),
                alert.description(),
                alert.rawMetrics(),
                alert.alertId(),
                alert.correlationId()
        );
    }

    public AlertSubmission toProto(GeneratedAlert alert) {

        String resolvedSourceId =
                sourceIdResolver.resolve(alert.sourceId()).toString();

        return AlertSubmission.newBuilder()
                .setSourceId(resolvedSourceId)
                .setDepartment(alert.department())
                .setTitle(alert.title())
                .setDescription(alert.description())
                .putAllRawMetrics(alert.rawMetrics())
                .setAlertId(alert.alertId())
                .setCorrelationId(alert.correlationId())
                .build();
    }
}