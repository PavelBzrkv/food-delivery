package com.bzrkv.food_delivery.integration;

import com.bzrkv.food_delivery.dto.request.UserRequestDTO;
import com.bzrkv.food_delivery.dto.response.UserResponseDTO;
import com.bzrkv.food_delivery.model.User;
import com.bzrkv.food_delivery.repository.UserRepository;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.as;
import static org.assertj.core.api.Assertions.assertThat;

public class UserIntegrationTest extends BaseIntegrationTest {
    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    User existingUser;

    @BeforeEach
    void setUp() {
        existingUser = new User();
        existingUser.setUsername("Ivan");
        existingUser.setPassword("some_pwd");
        existingUser.setEmail("Ivan@mail.com");
        existingUser.setRole("USER");
    }

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    @Test
    void shouldRegisterUserSuccess() {
        UserRequestDTO request = new UserRequestDTO("Ivan", "secret_pwd", "Ivan@mail.com");

        var response = restTemplate.postForEntity("/api/users", request,
                UserResponseDTO.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getUsername()).isEqualTo("Ivan");
        assertThat(response.getBody().getEmail()).isEqualTo("Ivan@mail.com");

        var userInDb = userRepository.findAll();
        assertThat(userInDb).hasSize(1);

        var savedUser = userInDb.get(0);
        assertThat(savedUser.getUsername()).isEqualTo("Ivan");
        assertThat(savedUser.getEmail()).isEqualTo("Ivan@mail.com");
        assertThat(savedUser.getRole()).isEqualTo("USER");
        assertThat(savedUser.getId()).isNotNull();
    }

    @Test
    void shouldReturnConflictWhenEmailAlreadyExists() {
        userRepository.save(existingUser);
        assertThat(userRepository.count()).isEqualTo(1);

        var duplicateRequest = new UserRequestDTO();
        duplicateRequest.setUsername("Alex");
        duplicateRequest.setPassword("some_pwd");
        duplicateRequest.setEmail("Ivan@mail.com");

        var response = restTemplate.postForEntity("/api/users", duplicateRequest,
                Object.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldReturnConflictWhenUserAlreadyExists() {
        userRepository.save(existingUser);
        assertThat(userRepository.count()).isEqualTo(1);

        var duplicateRequest = new UserRequestDTO();
        duplicateRequest.setUsername("Ivan");
        duplicateRequest.setPassword("some_pwd");
        duplicateRequest.setEmail("Alex@mail.com");

        var response = restTemplate.postForEntity("/api/users", duplicateRequest,
                Object.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(userRepository.count()).isEqualTo(1);
    }
}
