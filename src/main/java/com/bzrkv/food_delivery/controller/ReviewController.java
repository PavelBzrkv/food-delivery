package com.bzrkv.food_delivery.controller;

import com.bzrkv.food_delivery.dto.request.ReviewRequestDTO;
import com.bzrkv.food_delivery.dto.response.ReviewResponseDTO;
import com.bzrkv.food_delivery.mapper.ReviewMapper;
import com.bzrkv.food_delivery.model.Review;
import com.bzrkv.food_delivery.security.CustomUserDetails;
import com.bzrkv.food_delivery.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/reviews", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Tag(name = "Отзывы", description = "Создание и просмотр отзывов к блюдам")
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewMapper reviewMapper;

    @PostMapping
    @Operation(summary = "Оставить отзыв к блюду", description = "Создаёт новый отзыв с оценкой и комментарием от имени авторизованного пользователя")
    public ReviewResponseDTO createNewReview(@AuthenticationPrincipal CustomUserDetails userDetails
            , @Valid @RequestBody ReviewRequestDTO reviewRequestDTO) {
        Long userId = userDetails.getUser().getId();
        Review savedReview = reviewService.createNewReview(userId,
                reviewRequestDTO.getDishId(),
                reviewRequestDTO.getRating(),
                reviewRequestDTO.getComment());

        return reviewMapper.toResponseDTO(savedReview);
    }

    @GetMapping("/dish/{dishId}")
    @SecurityRequirements()
    @Operation(summary = "Получить отзывы по ID блюда", description = "Возвращает список всех отзывов для указанного блюда")
    public List<ReviewResponseDTO> getAllReviewsByDishId(@PathVariable Long dishId) {
        return reviewMapper.toResponseDTOList(reviewService.getAllReviewsByDishId(dishId));
    }
}
