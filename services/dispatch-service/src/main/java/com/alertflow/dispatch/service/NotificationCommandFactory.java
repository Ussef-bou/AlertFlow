package com.alertflow.dispatch.service;

import com.alertflow.dispatch.channel.NotificationChannel;
import com.alertflow.dispatch.exception.DispatchProcessingException;
import com.alertflow.dispatch.model.DispatchContext;
import com.alertflow.dispatch.model.DispatchPlan;
import com.alertflow.dispatch.producer.NotificationCommandProducer;
import com.omninetworks.alerting.v1.NotificationCommand;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationCommandFactory {

    private final List<NotificationChannel> channels;
    private final NotificationCommandProducer producer;

    public NotificationCommandFactory(
            List<NotificationChannel> channels,
            NotificationCommandProducer producer
    ) {
        this.channels = List.copyOf(channels);
        this.producer = producer;
    }

    public void createAndPublish(
            DispatchContext context,
            DispatchPlan plan
    ) {

        for (NotificationChannel channel : channels) {

            if (!channel.supports(context, plan)) {
                continue;
            }

            NotificationCommand command =
                    channel.createCommand(
                            context,
                            plan
                    );

            producer.publish(command);
        }
    }
}