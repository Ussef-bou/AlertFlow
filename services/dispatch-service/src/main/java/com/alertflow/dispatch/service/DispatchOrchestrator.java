package com.alertflow.dispatch.service;

import com.alertflow.dispatch.mapper.DispatchMapper;
import com.alertflow.dispatch.model.DispatchContext;
import com.alertflow.dispatch.model.DispatchPlan;
import com.omninetworks.alerting.v1.Alert;
import org.springframework.stereotype.Service;

@Service
public class DispatchOrchestrator {

    private final DispatchMapper dispatchMapper;
    private final DispatchPolicyService dispatchPolicyService;
    private final NotificationCommandFactory notificationCommandFactory;

    public DispatchOrchestrator(
            DispatchMapper dispatchMapper,
            DispatchPolicyService dispatchPolicyService,
            NotificationCommandFactory notificationCommandFactory
    ) {
        this.dispatchMapper = dispatchMapper;
        this.dispatchPolicyService = dispatchPolicyService;
        this.notificationCommandFactory =
                notificationCommandFactory;
    }

    public void dispatch(Alert alert) {

        DispatchContext context =
                dispatchMapper.toContext(alert);

        DispatchPlan plan =
                dispatchPolicyService.createPlan(context);

        notificationCommandFactory.createAndPublish(
                context,
                plan
        );
    }
}