package com.bzrkv.food_delivery.service;

import com.bzrkv.food_delivery.exception.ResourceNotFoundException;
import com.bzrkv.food_delivery.model.Dish;
import com.bzrkv.food_delivery.model.Review;
import com.bzrkv.food_delivery.model.User;
import com.bzrkv.food_delivery.repository.DishRepository;
import com.bzrkv.food_delivery.repository.ReviewRepository;
import com.bzrkv.food_delivery.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private DishRepository dishRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private ReviewService reviewService;

    private User testUser;
    private Dish testDish;
    private Review review1;
    private Review review2;
    private List<Review> existingReviews;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testDish = new Dish();
        testDish.setId(1L);
        testDish.setAverageRating(0.0);
        review1 = new Review();
        review1.setRating(4);
        review2 = new Review();
        review2.setRating(5);
        existingReviews = List.of(review1, review2);
    }

    @Test
    @DisplayName("Исключение, рейтинг отсутствует")
    void createNewReview_ShouldThrowBadRequest_WhenRatingIsNull() {
        var exception = assertThrows(ResponseStatusException.class,
                () -> reviewService.createNewReview(1L, 1L, null, ""));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Оценка должна быть в диапазоне от 1 до 5", exception.getReason());

        verifyNoInteractions(userRepository, dishRepository, reviewRepository);
    }

    @Test
    @DisplayName("Исключение, рейтинг меньше 0")
    void createNewReview_ShouldThrowBadRequest_WhenRatingLessThanOne() {
        var exception = assertThrows(ResponseStatusException.class,
                () -> reviewService.createNewReview(1L, 1L, 0, ""));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Оценка должна быть в диапазоне от 1 до 5", exception.getReason());

        verifyNoInteractions(userRepository, dishRepository, reviewRepository);
    }

    @Test
    @DisplayName("Исключение, рейтинг больше 5")
    void createNewReview_ShouldThrowBadRequest_WhenRatingGreaterThanFive() {
        var exception = assertThrows(ResponseStatusException.class,
                () -> reviewService.createNewReview(1L, 1L, 6, ""));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Оценка должна быть в диапазоне от 1 до 5", exception.getReason());

        verifyNoInteractions(userRepository, dishRepository, reviewRepository);
    }

    @Test
    @DisplayName("Исключение, пользователь не существует")
    void createNewReview_ShouldThrowResourceNotFound_WhenUserDoesNotExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        var exception = assertThrows(ResourceNotFoundException.class,
                () -> reviewService.createNewReview(1L, 1L, 5, ""));

        assertEquals("Пользователь не найден", exception.getMessage());

        verify(dishRepository, never()).findById(anyLong());
        verify(reviewRepository, never()).save(any(Review.class));
    }

    @Test
    @DisplayName("Исключение, блюдо не существует")
    void createNewReview_ShouldThrowResourceNotFound_WhenDishDoesNotExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(dishRepository.findById(1L)).thenReturn(Optional.empty());

        var exception = assertThrows(ResourceNotFoundException.class,
                () -> reviewService.createNewReview(1L, 1L, 5, ""));

        assertEquals("Блюдо не найдено", exception.getMessage());

        verify(reviewRepository, never()).save(any(Review.class));
    }

    @Test
    @DisplayName("Успешное создание отзыва")
    void createNewReview_ShouldSaveReviewAndCalculateAverageRating_WhenSuccess() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(dishRepository.findById(1L)).thenReturn(Optional.of(testDish));
        when(reviewRepository.findByDishId(1L)).thenReturn(existingReviews);
        when(reviewRepository.save(any(Review.class))).
                thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        var savedNewReview = reviewService.createNewReview(1L, 1L, 5, "tasty");

        assertNotNull(savedNewReview);
        assertEquals(5, savedNewReview.getRating());
        assertEquals("tasty", savedNewReview.getComment());
        assertEquals(4.7, testDish.getAverageRating());

        verify(dishRepository).save(testDish);
        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    @DisplayName("Успешное получение всех отзывов определенного блюда")
    void getAllReviewsByDishId_ShouldReturnListOfReviews() {
        when(reviewRepository.findByDishId(1L)).thenReturn(existingReviews);

        var reviews = reviewService.getAllReviewsByDishId(1L);

        assertNotNull(reviews);
        assertEquals(2, reviews.size());

        verify(reviewRepository).findByDishId(1L);
    }
}
