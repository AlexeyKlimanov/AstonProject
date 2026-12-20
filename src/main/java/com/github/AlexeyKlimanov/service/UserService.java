package com.github.AlexeyKlimanov.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.github.AlexeyKlimanov.dto.UserRequest;
import com.github.AlexeyKlimanov.entity.User;
import com.github.AlexeyKlimanov.exception.EmailAlreadyExistsException;
import com.github.AlexeyKlimanov.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;

    UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Transactional
    public User createUser(UserRequest request){
        userRepository.findByEmail(request.email()).ifPresent(x -> {
            throw new EmailAlreadyExistsException("Такой email " + request.email() + " уже существует!");
        });

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setAge(request.age());
        user.setRegisteredAt(LocalDateTime.now());
        return userRepository.save(user);
    }
}
