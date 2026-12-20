package com.github.AlexeyKlimanov.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.AlexeyKlimanov.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByName(String name);
    Optional<User> findByEmail(String email);
    Optional<User> findByAge(Integer age);
}
