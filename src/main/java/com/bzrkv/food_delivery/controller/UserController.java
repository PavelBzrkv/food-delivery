package com.bzrkv.food_delivery.controller;

import com.bzrkv.food_delivery.dto.request.UserRequestDTO;
import com.bzrkv.food_delivery.dto.response.UserResponseDTO;
import com.bzrkv.food_delivery.mapper.UserMapper;
import com.bzrkv.food_delivery.model.User;
import com.bzrkv.food_delivery.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/users", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @PostMapping
    public UserResponseDTO registerUser(@RequestBody UserRequestDTO userRequestDTO) {
        // 1. Переводим входящий DTO в сущность User
        User user = userMapper.toEntity(userRequestDTO);

        // 2. Отправляем в сервис (где проставится роль и захешируется пароль)
        User savedUser = userService.registerUser(user);

        return userMapper.toResponseDTO(savedUser);
    }
}
