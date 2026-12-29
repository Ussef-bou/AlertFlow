    package com.alertflow.decision.service;

    import com.alertflow.decision.client.DestinationResolverClient;
    import com.alertflow.decision.model.AssignmentResult;
    import com.alertflow.decision.model.DecisionContext;
    import com.alertflow.decision.model.DecisionEvaluation;
    import org.springframework.stereotype.Service;

    @Service
    public class AssignmentManager {

        private static final int INITIAL_ESCALATION_LEVEL = 1;

        private final DestinationResolverClient destinationResolverClient;

        public AssignmentManager(
                DestinationResolverClient destinationResolverClient
        ) {
            this.destinationResolverClient =
                    destinationResolverClient;
        }

        public AssignmentResult assign(
                DecisionContext context,
                DecisionEvaluation evaluation
        ) {

            return destinationResolverClient.resolve(
                    context.department(),
                    INITIAL_ESCALATION_LEVEL
            );
        }
    }