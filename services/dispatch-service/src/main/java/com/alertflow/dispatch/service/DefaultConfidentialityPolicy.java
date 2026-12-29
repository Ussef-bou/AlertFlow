package com.alertflow.dispatch.service;

import com.alertflow.dispatch.exception.DispatchProcessingException;
import com.alertflow.dispatch.model.DispatchContext;
import com.omninetworks.alerting.v1.ConfidentialityLevel;
import org.springframework.stereotype.Component;

@Component
public class DefaultConfidentialityPolicy
        implements ConfidentialityPolicy {

    @Override
    public String buildMessage(
            DispatchContext context
    ) {

        return switch (context.confidentialityLevel()) {

            case PUBLIC, INTERNAL, CONFIDENTIAL -> """
                    Alert: %s
                    Severity: %s
                    Department: %s

                    %s
                    """.formatted(
                    context.alertId(),
                    context.severity().name(),
                    context.department(),
                    context.description()
            );

            case RESTRICTED -> """
                    Restricted Alert

                    Alert ID: %s
                    Severity: %s
                    Department: %s

                    Access to detailed information is restricted.
                    """.formatted(
                    context.alertId(),
                    context.severity().name(),
                    context.department()
            );

            case CONFIDENTIALITY_UNSPECIFIED ->
                    throw new DispatchProcessingException(
                            "Confidentiality level is unspecified"
                    );

            default ->
                    throw new DispatchProcessingException(
                            "Unknown confidentiality level: "
                                    + context.confidentialityLevel()
                    );
        };
    }

    @Override
    public String buildSubject(
            DispatchContext context
    ) {

        return switch (context.confidentialityLevel()) {

            case PUBLIC, INTERNAL, CONFIDENTIAL ->
                    "[" + context.severity().name() + "] "
                            + context.title();

            case RESTRICTED ->
                    "[RESTRICTED] "
                            + context.severity().name();

            case CONFIDENTIALITY_UNSPECIFIED ->
                    throw new DispatchProcessingException(
                            "Confidentiality level is unspecified"
                    );

            default ->
                    throw new DispatchProcessingException(
                            "Unknown confidentiality level: "
                                    + context.confidentialityLevel()
                    );
        };
    }

    @Override
    public boolean supports(
            ConfidentialityLevel level
    ) {

        if (level == null) {
            return false;
        }

        return level !=
                ConfidentialityLevel.CONFIDENTIALITY_UNSPECIFIED;
    }
}