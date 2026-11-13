package com.bzrkv.food_delivery.service;

import com.bzrkv.food_delivery.exception.ResourceNotFoundException;
import com.bzrkv.food_delivery.model.Dish;
import com.bzrkv.food_delivery.model.Review;
import com.bzrkv.food_delivery.model.User;
import com.bzrkv.food_delivery.repository.DishRepository;
import com.bzrkv.food_delivery.repository.ReviewRepository;
import com.bzrkv.food_delivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final DishRepository dishRepository;

    @Transactional
    public Review createNewReview(Long userId, Long dishId, Integer rating, String comment) {

        // Валидация диапазона оценки
        if (rating == null || rating < 1 || rating > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Оценка должна быть в диапазоне от 1 до 5");
        }
        // Поиск пользователя и блюда
        User user = userRepository.findById(userId).orElseThrow(()
                -> new ResourceNotFoundException("Пользователь не найден"));

        Dish dish = dishRepository.findById(dishId).orElseThrow(()
                -> new ResourceNotFoundException("Блюдо не найдено"));

        // Создание и сохранение отзыва
        Review newReview = new Review();
        newReview.setUser(user);
        newReview.setDish(dish);
        newReview.setCreatedAt(LocalDateTime.now());
        newReview.setRating(rating);
        newReview.setComment(comment);

        // Динамический пересчет среднего рейтинга блюда
        List<Review> reviewsList = reviewRepository.findByDishId(dishId);
        double sum = rating;
        for (Review review : reviewsList) {
            sum += review.getRating();
        }
        double averageRating = reviewsList.isEmpty() ? sum / 1 : sum / (reviewsList.size() + 1);

        // Округляем до одного знака после запятой
        double roundedRating = Math.round(averageRating * 10.0) / 10.0;

        // Обновление и сохранение сущности блюда
        dish.setAverageRating(roundedRating);
        dishRepository.save(dish);

        return reviewRepository.save(newReview);
    }

    @Transactional(readOnly = true)
    public List<Review> getAllReviewsByDishId(Long dishId) {
        return reviewRepository.findByDishId(dishId);
    }
}
