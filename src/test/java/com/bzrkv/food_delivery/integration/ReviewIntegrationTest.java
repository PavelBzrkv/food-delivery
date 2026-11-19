package com.bzrkv.food_delivery.integration;

import com.bzrkv.food_delivery.dto.request.ReviewRequestDTO;
import com.bzrkv.food_delivery.dto.response.ReviewResponseDTO;
import com.bzrkv.food_delivery.model.*;
import com.bzrkv.food_delivery.repository.CategoryRepository;
import com.bzrkv.food_delivery.repository.DishRepository;
import com.bzrkv.food_delivery.repository.ReviewRepository;
import com.bzrkv.food_delivery.repository.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;

import com.bzrkv.food_delivery.security.CustomUserDetails;
import com.bzrkv.food_delivery.security.JwtService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ReviewIntegrationTest extends BaseIntegrationTest {
    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private JwtService jwtService;

    private User user;
    private Category pizzaCategory;
    private Dish dish;
    private String authToken;


    @BeforeEach
    void setUp() {
        user = new User();
        user.setUsername("Ivan");
        user.setPassword("password");
        user.setEmail("ivan@example.com");
        user.setRole(Role.USER);
        user = userRepository.save(user);

        // Генерируем реальный JWT-токен для нашего тестового Ивана
        authToken = jwtService.generateToken(new CustomUserDetails(user));

        pizzaCategory = new Category();
        pizzaCategory.setName("Пицца");
        pizzaCategory = categoryRepository.save(pizzaCategory);

        dish = new Dish(null, "Пицца Маргарита", "Томаты, моцарелла, базилик",
                BigDecimal.valueOf(550.0), "urlimagine", 0.0, pizzaCategory);
        dish = dishRepository.save(dish);
    }

    @AfterEach
    void tearDown() {
        reviewRepository.deleteAll();
        userRepository.deleteAll();
        dishRepository.deleteAll();
        categoryRepository.deleteAll();
    }

    @Test
    void shouldCreateNewReviewSuccess() {
        ReviewRequestDTO request = new ReviewRequestDTO(dish.getId(), 4, "Testy");

        var response = restTemplate.exchange("/api/reviews",
                HttpMethod.POST,
                createAuthEntity(request),
                ReviewResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull()
                .extracting(ReviewResponseDTO::getUsername).isEqualTo("Ivan");

        var reviews = reviewRepository.findByDishId(dish.getId());
        assertThat(reviews).hasSize(1);

        var savedNewReview = reviews.get(0);
        assertThat(savedNewReview.getId()).isNotNull();
        assertThat(savedNewReview.getRating()).isEqualTo(4);
        assertThat(savedNewReview.getComment()).isEqualTo("Testy");

        var updatedDish = dishRepository.findById(dish.getId()).orElseThrow();
        assertThat(updatedDish.getAverageRating()).isEqualTo(4.0);
    }

    @Test
    void shouldGetAllReviewsByDishIdSuccess() {
        // Создаем и сохраняем отзыв в базу напрямую
        var review = new Review();
        review.setUser(user);
        review.setDish(dish);
        review.setRating(5);
        review.setComment("Отличная пицца!");
        review.setCreatedAt(LocalDateTime.now());
        reviewRepository.save(review);

        var response = restTemplate.getForEntity("/api/reviews/dish/" + dish.getId(),
                ReviewResponseDTO[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull().hasSize(1);
        assertThat(response.getBody()[0].getComment()).isEqualTo("Отличная пицца!");
        assertThat(response.getBody()[0].getRating()).isEqualTo(5);
    }

    @Test
    void shouldReturnBadRequestWhenRatingIsInvalid() {
        var request = new ReviewRequestDTO(dish.getId(), 6, "Слишком высокая оценка");

        var response = restTemplate.exchange("/api/reviews",
                HttpMethod.POST,
                createAuthEntity(request),
                Object.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(reviewRepository.findAll()).isEmpty();
    }

    @Test
    void shouldReturnForbiddenWhenUserIsNotAuthenticated() {
        var request = new ReviewRequestDTO(dish.getId(), 5, "Отзыв от несуществующего юзера");

        var response = restTemplate.postForEntity("/api/reviews",
                request,
                Object.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(reviewRepository.findAll()).isEmpty();
    }

    @Test
    void shouldReturnNotFoundWhenDishDoesNotExist() {
        var request = new ReviewRequestDTO(99999L, 5, "Отзыв на несуществующее блюдо");

        var response = restTemplate.exchange("/api/reviews",
                HttpMethod.POST,
                createAuthEntity(request),
                Object.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(reviewRepository.findAll()).isEmpty();
    }

    private <T> HttpEntity<T> createAuthEntity(T body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(authToken);
        return new HttpEntity<>(body, headers);
    }
}
