package com.alertflow.decision.client;

import com.alertflow.decision.model.AssignmentResult;

public interface DestinationResolverClient {

    AssignmentResult resolve(
            String department,
            int escalationLevel
    );
}