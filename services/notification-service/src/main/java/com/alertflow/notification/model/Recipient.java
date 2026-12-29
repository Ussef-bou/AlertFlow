package com.alertflow.notification.model;

public record Recipient(
        String userId,
        String fullName,
        String email
) {

    public Recipient {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException(
                    "userId must not be blank"
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "email must not be blank"
            );
        }
    }
}