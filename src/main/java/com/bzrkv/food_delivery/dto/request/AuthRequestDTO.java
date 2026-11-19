package com.bzrkv.food_delivery.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

    @Data
    public class AuthRequestDTO {

        @NotBlank(message = "Логин не может быть пустым")
        private String username;

        @NotBlank(message = "Пароль не может быть пустым")
        private String password;
    }
