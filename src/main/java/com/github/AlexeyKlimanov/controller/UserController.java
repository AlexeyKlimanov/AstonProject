package com.github.AlexeyKlimanov.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.github.AlexeyKlimanov.dto.UserEvent;
import com.github.AlexeyKlimanov.dto.UserRequest;
import com.github.AlexeyKlimanov.dto.UserResponse;
import com.github.AlexeyKlimanov.notification.NotificationProducer;
import com.github.AlexeyKlimanov.notification.NotificationSender;
import com.github.AlexeyKlimanov.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final NotificationSender sender;

    UserController(UserService userService, NotificationProducer sender){
        this.userService = userService;
        this.sender = sender;
    }

    @PostMapping
    public UserResponse create(@Valid @RequestBody UserRequest request){
        UserResponse response = userService.createUser(request);
        sender.sendUserCreated(new UserEvent(response.id(), response.name(), response.email(), response.age(), response.registeredAt()));
        return response;
    }

    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    @GetMapping
    public List<UserResponse> getAll() {
        return userService.getAll();
    }

    @GetMapping("/search")
    public List<UserResponse> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Integer age){
        return userService.search(name, email, age);
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id,
                       @Valid @RequestBody UserRequest request){
        return userService.updateUser(id, request.name(), request.email(), request.age());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        UserResponse response = userService.getById(id);
        userService.deleteById(id);
        sender.sendUserDeleted(response);
        return ResponseEntity.noContent().build();
    }
}
