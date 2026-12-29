package com.alertflow.dispatch.exception;

public class DispatchProcessingException extends RuntimeException {

    public DispatchProcessingException(String message) {
        super(message);
    }

    public DispatchProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}