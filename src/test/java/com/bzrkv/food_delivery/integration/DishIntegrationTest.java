package com.bzrkv.food_delivery.integration;

import com.bzrkv.food_delivery.dto.request.DishRequestDTO;
import com.bzrkv.food_delivery.dto.response.DishResponseDTO;
import com.bzrkv.food_delivery.model.Category;
import com.bzrkv.food_delivery.model.Role;
import com.bzrkv.food_delivery.model.User;
import com.bzrkv.food_delivery.repository.CategoryRepository;
import com.bzrkv.food_delivery.repository.DishRepository;
import com.bzrkv.food_delivery.repository.UserRepository;
import com.bzrkv.food_delivery.security.CustomUserDetails;
import com.bzrkv.food_delivery.security.JwtService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

public class DishIntegrationTest extends BaseIntegrationTest {
    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    private String adminToken;

    @BeforeEach
    void setUp() {
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword("password");
        admin.setEmail("admin@example.com");
        admin.setRole(Role.ADMIN);
        admin = userRepository.save(admin);

        adminToken = jwtService.generateToken(new CustomUserDetails(admin));

    }

    @AfterEach
    void tearDown() {
        dishRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void shouldCreateDishSuccessfully() {
        Category category = new Category();
        category.setName("Пицца");
        Category pizzaCategory = categoryRepository.save(category);

        DishRequestDTO request = new DishRequestDTO("Пицца Маргарита", "Томаты, моцарелла, базилик",
                BigDecimal.valueOf(550.0), "urlimagine", pizzaCategory.getId());

        var response = restTemplate.exchange("/api/dishes",
                HttpMethod.POST,
                createAuthEntity(request),
                DishResponseDTO.class);

        // Шаг 1. Проверяем HTTP-ответ от контроллера
        // Проверяем, что сервер вернул успешный статус (200 OK или 201 CREATED)
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        // Проверяем, что тело ответа от API пришло и оно не пустое
        assertThat(response.getBody()).isNotNull();
        // Проверяем, что в DTO ответа вернулось правильное имя блюда
        assertThat(response.getBody().getName()).isEqualTo("Пицца Маргарита");
        assertThat(response.getBody().getDescription()).isEqualTo("Томаты, моцарелла, базилик");
        assertThat(response.getBody().getPrice()).isEqualByComparingTo("550.0");
        assertThat(response.getBody().getImageUrl()).isEqualTo("urlimagine");

        // Шаг 2. Проверяем реальное состояние базы данных PostgreSQL в Docker
        var dishesInDb = dishRepository.findAll();
        // Проверяем, что в таблице появилась ровно 1 запись
        assertThat(dishesInDb).hasSize(1);

        // Берем это блюдо из базы и проверяем его поля
        var savedDish = dishesInDb.get(0);
        assertThat(savedDish.getName()).isEqualTo("Пицца Маргарита");
        assertThat(savedDish.getDescription()).isEqualTo("Томаты, моцарелла, базилик");
        assertThat(savedDish.getImageUrl()).isEqualTo("urlimagine");
        // Проверяем, что база данных автоматически сгенерировала ID для блюда
        assertThat(savedDish.getId()).isNotNull();
    }

    @Test
    @DisplayName("Ошибка создания блюда, если указанной категории не существует")
    void shouldReturn4xxWhenCategoryDoesNotExist() {
        DishRequestDTO request = new DishRequestDTO("Пицца Маргарита", "Томаты, моцарелла, базилик",
                BigDecimal.valueOf(550.0), "urlimagine", 999L);

        var response = restTemplate.exchange("/api/dishes",
                HttpMethod.POST,
                createAuthEntity(request),
                Object.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        var dishesInDb = dishRepository.findAll();

        assertThat(dishesInDb.isEmpty()).isTrue();
    }

    private <T> HttpEntity<T> createAuthEntity(T body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        return new HttpEntity<>(body, headers);
    }
}
