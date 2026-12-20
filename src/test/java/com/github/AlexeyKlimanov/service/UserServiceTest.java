package com.github.AlexeyKlimanov.service;

import com.github.AlexeyKlimanov.dto.UserRequest;
import com.github.AlexeyKlimanov.dto.UserResponse;
import com.github.AlexeyKlimanov.entity.User;
import com.github.AlexeyKlimanov.exception.EmailAlreadyExistsException;
import com.github.AlexeyKlimanov.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_savesUser_whenEmailIsFree(){
        when(userRepository.findByEmail("alex@test.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        UserResponse response = userService.createUser(new UserRequest("Alex", "alex@test.com", 23));

        assertThat(response.name()).isEqualTo("Alex");
        assertThat(response.email()).isEqualTo("alex@test.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_throws_whenEmailExists(){
        when(userRepository.findByEmail("alex@test.com"))
                .thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> userService.createUser(new UserRequest("Alex", "alex@test.com", 23)))
                .isInstanceOf(EmailAlreadyExistsException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void getById_throws_whenUserNotFound(){
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(999L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void updateUser_allowsSameEmail(){
        User existing = new User();
        existing.setId(1L);
        existing.setEmail("alex@test.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail("alex@test.com")).thenReturn(Optional.of(existing));

        UserResponse response = userService.updateUser(1L, "NewName", "alex@test.com", 24);

        assertThat(response.name()).isEqualTo("NewName");
    }

    @Test
    void updateUser_throws_whenEmailBelongsToAnotherUser(){
        User existing = new User();
        existing.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        User other = new User();
        other.setId(2L);
        when(userRepository.findByEmail("other@test.com"))
                .thenReturn(Optional.of(other));

        assertThatThrownBy(() -> userService.updateUser(1L, "NewName", "other@test.com", 24))
                .isInstanceOf(EmailAlreadyExistsException.class);
    }

    @Test
    void deleteById_deletes_whenUserExists(){
        User existing = new User();
        existing.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        userService.deleteById(1L);

        verify(userRepository).delete(existing);
    }

    @Test
    void deleteById_throws_whenUserNotFound(){
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteById(999L))
                .isInstanceOf(EntityNotFoundException.class);

        verify(userRepository, never()).delete(any(User.class));
    }
}
