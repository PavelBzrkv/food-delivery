package com.bzrkv.food_delivery.controller;

import com.bzrkv.food_delivery.dto.response.UserResponseDTO;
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

    @PostMapping
    public UserResponseDTO registerUser(@RequestBody User user) {
        User savedUser = userService.registerUser(user);


        return new UserResponseDTO(savedUser.getId(),
                savedUser.getUsername(), savedUser.getEmail());
    }


}
