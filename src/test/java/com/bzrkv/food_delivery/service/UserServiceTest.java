package com.bzrkv.food_delivery.service;

import com.bzrkv.food_delivery.model.Role;
import com.bzrkv.food_delivery.model.User;
import com.bzrkv.food_delivery.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUser() {
        user = new User();
        user.setUsername("Mike");
        user.setEmail("a@mail.ru");
    }

    @Test
    @DisplayName("Успешная регистрация пользователя")
    void registerUser_Success() {
        when(passwordEncoder.encode(any())).thenReturn("encoded_password");
        when(userRepository.existsByUsername(user.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        User userTest = userService.registerUser(user);

        assertNotNull(userTest);
        assertEquals(user.getUsername(), userTest.getUsername());
        assertEquals(user.getEmail(), userTest.getEmail());
        assertEquals(Role.USER, userTest.getRole());
        assertEquals("encoded_password", userTest.getPassword());

        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Исключение, такое имя уже существует")
    void registerUser_WhenUsernameExists_ThrowsException(){
        when(userRepository.existsByUsername(user.getUsername())).thenReturn(true);

        var exception = assertThrows(ResponseStatusException.class,
                ()-> userService.registerUser(user));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Такой пользователь уже существует", exception.getReason());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Исключение, такая почта уже существует")
    void registerUser_WhenEmailExists_ThrowsException(){
        when(userRepository.existsByUsername(user.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(true);

        var exception = assertThrows(ResponseStatusException.class,
                ()-> userService.registerUser(user));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Такой email уже существует", exception.getReason());

        verify(userRepository, never()).save(any(User.class));
    }
}
