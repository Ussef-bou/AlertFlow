package com.alertflow.classification_service_java.config;

import com.omninetworks.alerting.v1.Alert;
import org.apache.kafka.common.serialization.Deserializer;

import java.util.Map;

public class AlertProtobufDeserializer
        implements Deserializer<Alert> {

    @Override
    public Alert deserialize(
            String topic,
            byte[] data
    ) {

        if (data == null) {
            return null;
        }

        try {
            return Alert.parseFrom(data);

        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Unable to deserialize Alert protobuf",
                    e
            );
        }
    }

    @Override
    public void configure(
            Map<String, ?> configs,
            boolean isKey
    ) {

    }

    @Override
    public void close() {

    }
}