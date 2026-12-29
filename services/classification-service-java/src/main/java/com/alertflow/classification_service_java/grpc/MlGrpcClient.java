package com.alertflow.classification_service_java.grpc;

import com.omninetworks.alerting.v1.ClassifierServiceGrpc;
import com.omninetworks.alerting.v1.ClassifyRequest;
import com.omninetworks.alerting.v1.ClassifyResponse;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Component
public class MlGrpcClient {

    @GrpcClient("ml-classifier")
    private ClassifierServiceGrpc.ClassifierServiceBlockingStub stub;

    public ClassifyResponse classify(ClassifyRequest request) {
        return stub.classify(request);
    }
}