package com.alertflow.dispatch.channel;

import com.alertflow.dispatch.model.DispatchContext;
import com.alertflow.dispatch.model.DispatchPlan;
import com.alertflow.dispatch.service.ConfidentialityPolicy;
import com.omninetworks.alerting.v1.NotificationChannelType;
import com.omninetworks.alerting.v1.NotificationCommand;
import org.springframework.stereotype.Component;

@Component
public class WebSocketChannel implements NotificationChannel {

    private final NotificationCommandBuilder commandBuilder;
    private final ConfidentialityPolicy confidentialityPolicy;

    public WebSocketChannel(
            NotificationCommandBuilder commandBuilder,
            ConfidentialityPolicy confidentialityPolicy
    ) {
        this.commandBuilder = commandBuilder;
        this.confidentialityPolicy = confidentialityPolicy;
    }

    @Override
    public NotificationChannelType getType() {
        return NotificationChannelType.WEBSOCKET;
    }

    @Override
    public boolean supports(
            DispatchContext context,
            DispatchPlan plan
    ) {
        return plan.channels().contains(getType())
                && confidentialityPolicy.supports(
                context.confidentialityLevel()
        );
    }

    @Override
    public NotificationCommand createCommand(
            DispatchContext context,
            DispatchPlan plan
    ) {

        return commandBuilder.build(
                context,
                plan,
                getType(),
                confidentialityPolicy.buildSubject(context),
                confidentialityPolicy.buildMessage(context)
        );
    }
}