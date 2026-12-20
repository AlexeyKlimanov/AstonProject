package com.github.AlexeyKlimanov.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.AlexeyKlimanov.dto.UserRequest;
import com.github.AlexeyKlimanov.entity.User;
import com.github.AlexeyKlimanov.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    UserController(UserService userService){
        this.userService = userService;
    }

    @PostMapping
    public User create(@Valid @RequestBody UserRequest userRequest){
        return userService.createUser(userRequest);
    }
}
