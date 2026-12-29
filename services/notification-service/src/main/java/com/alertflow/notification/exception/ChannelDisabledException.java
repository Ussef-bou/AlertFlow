package com.alertflow.notification.exception;

public class ChannelDisabledException extends NotificationProcessingException {

    public ChannelDisabledException(String message) {
        super(message);
    }

    public ChannelDisabledException(String message, Throwable cause) {
        super(message, cause);
    }


    @Override
    public boolean isRetryable() {
        return false;
    }
}