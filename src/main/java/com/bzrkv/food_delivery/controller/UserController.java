package com.bzrkv.food_delivery.controller;

import com.bzrkv.food_delivery.dto.request.UserRequestDTO;
import com.bzrkv.food_delivery.dto.response.UserResponseDTO;
import com.bzrkv.food_delivery.mapper.UserMapper;
import com.bzrkv.food_delivery.model.User;
import com.bzrkv.food_delivery.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/users", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Tag(name = "Пользователи", description = "Регистрация и управление профилем пользователя")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @PostMapping
    @SecurityRequirements()
    @Operation(summary = "Регистрация пользователя", description = "Создаёт нового пользователя с ролью USER и хеширует пароль")
    public UserResponseDTO registerUser(@RequestBody UserRequestDTO userRequestDTO) {
        // Переводим входящий DTO в сущность User
        User user = userMapper.toEntity(userRequestDTO);

        // Отправляем в сервис, там проставится роль и захешируется пароль
        User savedUser = userService.registerUser(user);

        return userMapper.toResponseDTO(savedUser);
    }
}
