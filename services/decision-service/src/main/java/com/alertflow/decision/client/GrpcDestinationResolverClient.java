    package com.alertflow.decision.client;

    import com.alertflow.decision.exception.DecisionProcessingException;
    import com.alertflow.decision.model.AssignmentResult;
    import com.omninetworks.alerting.v1.DestinationResolverGrpc;
    import com.omninetworks.alerting.v1.ResolveDestinationRequest;
    import com.omninetworks.alerting.v1.ResolveDestinationResponse;
    import io.grpc.ManagedChannel;
    import io.grpc.ManagedChannelBuilder;
    import jakarta.annotation.PreDestroy;
    import org.springframework.beans.factory.annotation.Value;
    import org.springframework.stereotype.Component;

    @Component
    public class GrpcDestinationResolverClient
            implements DestinationResolverClient {

        private final ManagedChannel channel;

        private final DestinationResolverGrpc.DestinationResolverBlockingStub stub;

        public GrpcDestinationResolverClient(
                @Value("${destination-resolver.grpc.host:localhost}")
                String host,

                @Value("${destination-resolver.grpc.port:9086}")
                int port
        ) {

            this.channel = ManagedChannelBuilder
                    .forAddress(host, port)
                    .usePlaintext()
                    .build();

            this.stub =
                    DestinationResolverGrpc
                            .newBlockingStub(channel);
        }

        @Override
        public AssignmentResult resolve(
                String department,
                int escalationLevel
        ) {

            try {

                ResolveDestinationRequest request =
                        ResolveDestinationRequest.newBuilder()
                                .setDepartment(department)
                                .setRequiredSkill("")
                                .setEscalationLevel(escalationLevel)
                                .setIgnoreUnavailability(false)
                                .build();

                ResolveDestinationResponse response =
                        stub.resolveDestination(request);

                if (!response.getUserId().isBlank()) {

                    return AssignmentResult.assigned(
                            response.getUserId()
                    );
                }

                if (!response.getAvailableUserIdsList().isEmpty()) {

                    return AssignmentResult.fallback(
                            response.getAvailableUserIdsList()
                    );
                }

                return AssignmentResult.none();

            } catch (Exception e) {

                throw new DecisionProcessingException(
                        "Failed to resolve destination for department "
                                + department
                                + " at escalation level "
                                + escalationLevel,
                        e
                );
            }
        }

        @PreDestroy
        public void shutdown() {

            channel.shutdown();
        }
    }