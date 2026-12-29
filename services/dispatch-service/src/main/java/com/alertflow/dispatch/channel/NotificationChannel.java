package com.alertflow.dispatch.channel;

import com.alertflow.dispatch.model.DispatchContext;
import com.alertflow.dispatch.model.DispatchPlan;
import com.omninetworks.alerting.v1.NotificationChannelType;
import com.omninetworks.alerting.v1.NotificationCommand;

public interface NotificationChannel {

    NotificationChannelType getType();

    boolean supports(DispatchContext context, DispatchPlan plan);

    NotificationCommand createCommand(
            DispatchContext context,
            DispatchPlan plan
    );
}