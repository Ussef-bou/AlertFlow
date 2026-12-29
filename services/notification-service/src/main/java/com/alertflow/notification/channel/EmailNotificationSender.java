package com.alertflow.notification.channel;

import com.alertflow.notification.config.NotificationProperties;
import com.alertflow.notification.exception.NotificationProcessingException;
import com.alertflow.notification.model.NotificationContext;
import com.alertflow.notification.model.Recipient;
import com.alertflow.notification.resolver.RecipientResolver;
import com.omninetworks.alerting.v1.NotificationChannelType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationSender
        implements NotificationSender {

    private static final Logger log =
            LoggerFactory.getLogger(
                    EmailNotificationSender.class
            );

    private final JavaMailSender mailSender;
    private final NotificationProperties properties;
    private final RecipientResolver recipientResolver;

    public EmailNotificationSender(
            JavaMailSender mailSender,
            NotificationProperties properties,
            RecipientResolver recipientResolver
    ) {
        this.mailSender = mailSender;
        this.properties = properties;
        this.recipientResolver = recipientResolver;
    }

    @Override
    public NotificationChannelType getChannelType() {
        return NotificationChannelType.EMAIL;
    }

    @Override
    public void send(
            NotificationContext context
    ) {

        if (!properties.getEmail().isEnabled()) {

            throw new NotificationProcessingException(
                    "Email channel is disabled"
            );
        }

        Recipient recipient =
                recipientResolver.resolve(
                        context.recipientUserId()
                );

        SimpleMailMessage mail =
                new SimpleMailMessage();

        mail.setTo(recipient.email());

        mail.setFrom(
                properties.getEmail().getFrom()
        );

        mail.setSubject(
                context.subject()
        );

        mail.setText(
                context.message()
        );

        mailSender.send(mail);

        log.info(
                "Email notification sent: " +
                        "notificationId={}, recipientUserId={}",
                context.notificationId(),
                context.recipientUserId()
        );
    }
}