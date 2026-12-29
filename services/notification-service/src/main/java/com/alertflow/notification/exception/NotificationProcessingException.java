package com.alertflow.notification.exception;

public class NotificationProcessingException extends RuntimeException {

    private final boolean retryable;

    public NotificationProcessingException(String message) {
        super(message);
        this.retryable = true;
    }

    public NotificationProcessingException(String message, Throwable cause) {
        super(message, cause);
        this.retryable = true;
    }

    public NotificationProcessingException(String message, boolean retryable) {
        super(message);
        this.retryable = retryable;
    }

    public NotificationProcessingException(String message, Throwable cause, boolean retryable) {
        super(message, cause);
        this.retryable = retryable;
    }

    public boolean isRetryable() {
        return retryable;
    }
}