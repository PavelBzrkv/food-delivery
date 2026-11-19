package com.bzrkv.food_delivery.controller;

import com.bzrkv.food_delivery.dto.request.AuthRequestDTO;
import com.bzrkv.food_delivery.dto.response.AuthResponseDTO;
import com.bzrkv.food_delivery.security.CustomUserDetailsService;
import com.bzrkv.food_delivery.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

    @RestController
    @RequestMapping("/api/auth")
    @RequiredArgsConstructor
    public class AuthController {

        private final AuthenticationManager authenticationManager;
        private final CustomUserDetailsService userDetailsService;
        private final JwtService jwtService;

        @PostMapping("/login")
        public AuthResponseDTO login(@Valid @RequestBody AuthRequestDTO request) {
            // Проверяем логин и пароль через стандартный механизм Spring Security
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    request.getUsername(), request.getPassword()));

            // Если пароль верный, загружаем UserDetails и генерируем JWT-токен
            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
            String token = jwtService.generateToken(userDetails);

            return new AuthResponseDTO(token);
        }
    }

