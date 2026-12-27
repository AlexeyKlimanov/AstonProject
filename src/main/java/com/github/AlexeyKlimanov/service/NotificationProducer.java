package com.github.AlexeyKlimanov.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.github.AlexeyKlimanov.dto.UserEvent;
import com.github.AlexeyKlimanov.dto.UserResponse;

@Service
public class NotificationProducer {

    private final KafkaTemplate<String, UserEvent> kafkaTemplate;

    public NotificationProducer(KafkaTemplate<String, UserEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendUserCreated(UserEvent event) {
        kafkaTemplate.send("user-created-events", String.valueOf(event.id()), event);
    }

    public void sendUserDeleted(UserResponse response) {
        kafkaTemplate.send("user-deleted-events", String.valueOf(response.id()),
                    new UserEvent(response.id(), response.name(), response.email(), response.age(), response.registeredAt()));
    }
}