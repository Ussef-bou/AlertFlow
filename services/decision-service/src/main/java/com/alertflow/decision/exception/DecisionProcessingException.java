package com.alertflow.decision.exception;

public class DecisionProcessingException
        extends RuntimeException {

    public DecisionProcessingException(String message) {
        super(message);
    }

    public DecisionProcessingException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}