package com.alertflow.notification.resolver;

import com.alertflow.notification.config.NotificationProperties;
import com.alertflow.notification.model.Recipient;
import com.omninetworks.alerting.v1.DestinationResolverGrpc;
import com.omninetworks.alerting.v1.GetUserContactRequest;
import com.omninetworks.alerting.v1.GetUserContactResponse;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

@Component
public class DestinationResolverGrpcClient
        implements RecipientResolver {

    private final ManagedChannel channel;

    private final DestinationResolverGrpc
            .DestinationResolverBlockingStub stub;

    public DestinationResolverGrpcClient(
            NotificationProperties properties
    ) {

        this.channel =
                ManagedChannelBuilder
                        .forAddress(
                                properties.getRegistry().getHost(),
                                properties.getRegistry().getPort()
                        )
                        .usePlaintext()
                        .build();

        this.stub =
                DestinationResolverGrpc
                        .newBlockingStub(channel);
    }

    @Override
    public Recipient resolve(
            String userId
    ) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException(
                    "userId must not be blank"
            );
        }

        GetUserContactRequest request =
                GetUserContactRequest.newBuilder()
                        .setUserId(userId)
                        .build();

        GetUserContactResponse response =
                stub.getUserContact(request);

        return new Recipient(
                response.getUserId(),
                response.getUserFullName(),
                response.getUserEmail()
        );
    }

    @PreDestroy
    public void shutdown() {
        channel.shutdown();
    }
}