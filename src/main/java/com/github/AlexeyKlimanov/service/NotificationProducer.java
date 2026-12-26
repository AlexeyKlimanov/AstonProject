package com.github.AlexeyKlimanov.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.github.AlexeyKlimanov.dto.UserEvent;

@Service
public class NotificationProducer {

    private final KafkaTemplate<String, UserEvent> kafkaTemplate;

    public NotificationProducer(KafkaTemplate<String, UserEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendUserCreated(UserEvent event) {
        kafkaTemplate.send("user-events", String.valueOf(event.id()), event);
    }
}