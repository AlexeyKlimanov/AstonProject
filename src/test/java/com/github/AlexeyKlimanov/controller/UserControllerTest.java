package com.github.AlexeyKlimanov.controller;

import com.github.AlexeyKlimanov.dto.UserResponse;
import com.github.AlexeyKlimanov.exception.EmailAlreadyExistsException;
import com.github.AlexeyKlimanov.service.UserService;

import jakarta.persistence.EntityNotFoundException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void getById_returnsUser() throws Exception{
        when(userService.getById(1L)).thenReturn(
                new UserResponse(1L, "Alex", "alex@test.com", 23, LocalDateTime.now()));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alex"))
                .andExpect(jsonPath("$.email").value("alex@test.com"));
    }

    @Test
    void getById_returns404_whenNotFound() throws Exception{
        when(userService.getById(999L))
                .thenThrow(new EntityNotFoundException("Пользователь с id 999 не найден"));

        mockMvc.perform(get("/api/users/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void create_returns409_whenEmailExists() throws Exception{
        when(userService.createUser(any()))
                .thenThrow(new EmailAlreadyExistsException("alex@test.com"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alex\",\"email\":\"alex@test.com\",\"age\":23}"))
                .andExpect(status().isConflict());
    }

    @Test
    void create_returns400_whenNameIsBlank() throws Exception{
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"a@b.com\",\"age\":23}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_returns400_whenAgeIsNegative() throws Exception{
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alex\",\"email\":\"a@b.com\",\"age\":-23}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAll_returnsList() throws Exception{
        when(userService.getAll()).thenReturn(List.of(
                new UserResponse(1L, "Alex", "alex@test.com", 23, LocalDateTime.now())));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Alex"));
    }

    @Test
    void delete_returns204() throws Exception{
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void wrongMethod_returns405() throws Exception{
        mockMvc.perform(post("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isMethodNotAllowed());
    }
}
