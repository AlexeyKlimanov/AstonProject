package com.github.AlexeyKlimanov.notification;

import com.github.AlexeyKlimanov.dto.UserEvent;
import com.github.AlexeyKlimanov.dto.UserResponse;

public interface NotificationSender {
    void sendUserCreated(UserEvent event);
    void sendUserDeleted(UserResponse response);
}
