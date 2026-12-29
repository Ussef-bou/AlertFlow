package com.alertflow.decision.messaging;

import com.omninetworks.alerting.v1.Alert;

public interface DecisionEventPublisher {

    void publish(Alert alert);
}