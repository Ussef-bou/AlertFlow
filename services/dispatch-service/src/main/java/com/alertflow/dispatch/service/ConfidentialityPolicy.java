package com.alertflow.dispatch.service;

import com.alertflow.dispatch.model.DispatchContext;
import com.omninetworks.alerting.v1.ConfidentialityLevel;

public interface ConfidentialityPolicy {

    String buildMessage(DispatchContext context);

    String buildSubject(DispatchContext context);

    boolean supports(ConfidentialityLevel level);
}