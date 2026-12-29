package com.alertflow.notification.resolver;

import com.alertflow.notification.model.Recipient;

public interface RecipientResolver {

    Recipient resolve(String userId);
}