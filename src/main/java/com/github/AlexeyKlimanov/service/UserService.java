package com.github.AlexeyKlimanov.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.AlexeyKlimanov.dto.UserRequest;
import com.github.AlexeyKlimanov.entity.User;
import com.github.AlexeyKlimanov.exception.EmailAlreadyExistsException;
import com.github.AlexeyKlimanov.repository.UserRepository;
import com.github.AlexeyKlimanov.repository.UserSpecification;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;

    UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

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

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с id " + id + " не найден"));
    }

    @Transactional(readOnly = true)
    public List<User> getAll() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<User> search(String name, String email, Integer age){
        Specification<User> spec = UserSpecification.searchUsers(name, email, age);
        return userRepository.findAll(spec);
    }

    public User updateUser(Long id, String name, String email, Integer age){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с id " + id + " не найден"));

        userRepository.findByEmail(email).ifPresent(existing -> {
            if(!existing.getId().equals(id)){
                throw new EmailAlreadyExistsException(email);
            }
        });

        user.setName(name);
        user.setEmail(email);
        user.setAge(age);
        return user;
    }

    public void deleteById(Long id){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь с id " + id + " не найден"));
        userRepository.delete(user);
    }
}
