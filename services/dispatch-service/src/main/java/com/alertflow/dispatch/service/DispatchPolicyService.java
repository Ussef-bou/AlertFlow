package com.alertflow.dispatch.service;

import com.alertflow.dispatch.config.DispatchProperties;
import com.alertflow.dispatch.exception.DispatchProcessingException;
import com.alertflow.dispatch.model.DispatchContext;
import com.alertflow.dispatch.model.DispatchPlan;
import com.omninetworks.alerting.v1.NotificationChannelType;
import com.omninetworks.alerting.v1.Severity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DispatchPolicyService {

    private final DispatchProperties properties;

    public DispatchPolicyService(
            DispatchProperties properties
    ) {
        this.properties = properties;
    }

    public DispatchPlan createPlan(
            DispatchContext context
    ) {

        if (context == null) {
            throw new DispatchProcessingException(
                    "DispatchContext must not be null"
            );
        }

        List<NotificationChannelType> channels =
                determineChannels(context);

        if (channels.isEmpty()) {
            throw new DispatchProcessingException(
                    "No notification channel available for alert "
                            + context.alertId()
            );
        }

        return new DispatchPlan(
                context.assignedUserId(),
                channels
        );
    }

    private List<NotificationChannelType> determineChannels(
            DispatchContext context
    ) {

        List<NotificationChannelType> channels =
                new ArrayList<>();

        if (isWebSocketEnabled()) {
            channels.add(
                    NotificationChannelType.WEBSOCKET
            );
        }

        if (isEmailAllowed(context)
                && isEmailEnabled()) {

            channels.add(
                    NotificationChannelType.EMAIL
            );
        }

        return channels;
    }

    private boolean isWebSocketEnabled() {

        return properties.getChannels()
                .getWebsocket()
                .isEnabled();
    }

    private boolean isEmailEnabled() {

        return properties.getChannels()
                .getEmail()
                .isEnabled();
    }

    private boolean isEmailAllowed(
            DispatchContext context
    ) {

        Severity severity = context.severity();

        return severity == Severity.MAJOR
                || severity == Severity.CRITICAL;
    }
}