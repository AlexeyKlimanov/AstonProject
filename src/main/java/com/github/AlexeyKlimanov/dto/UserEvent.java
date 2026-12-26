package com.github.AlexeyKlimanov.dto;

import java.time.LocalDateTime;

public record UserEvent(Long id, String name, String email, Integer age, LocalDateTime createdAt) {}
