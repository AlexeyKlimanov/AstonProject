package com.github.AlexeyKlimanov.notification;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.github.AlexeyKlimanov.dto.UserEvent;
import com.github.AlexeyKlimanov.dto.UserResponse;

@Service
@ConditionalOnProperty(name = "notification.delivery", havingValue = "rest")
public class NotificationClient implements NotificationSender{

    private final RestClient restClient;

    public NotificationClient(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://localhost:8081").build();
    }

    public void sendUserCreated(UserEvent event) {
        restClient.post()
                .uri("/api/notifications/user-created")
                .contentType(MediaType.APPLICATION_JSON)
                .body(event)
                .retrieve()
                .toBodilessEntity();
    }

    public void sendUserDeleted(UserResponse response) {
        restClient.post()
                .uri("/api/notifications/user-deleted")
                .contentType(MediaType.APPLICATION_JSON)
                .body(response)
                .retrieve()
                .toBodilessEntity();
    }
}