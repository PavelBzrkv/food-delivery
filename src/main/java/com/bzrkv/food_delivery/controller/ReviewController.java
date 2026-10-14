package com.bzrkv.food_delivery.controller;

import com.bzrkv.food_delivery.dto.request.ReviewRequestDTO;
import com.bzrkv.food_delivery.dto.response.ReviewResponseDTO;
import com.bzrkv.food_delivery.exception.ResourceNotFoundException;
import com.bzrkv.food_delivery.mapper.ReviewMapper;
import com.bzrkv.food_delivery.model.Review;
import com.bzrkv.food_delivery.model.User;
import com.bzrkv.food_delivery.service.DishService;
import com.bzrkv.food_delivery.service.ReviewService;
import com.bzrkv.food_delivery.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping(value = "/api/reviews", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewMapper reviewMapper;

    @PostMapping
    public ReviewResponseDTO createNewReview(@Valid @RequestBody ReviewRequestDTO reviewRequestDTO) {

        Review savedReview = reviewService.createNewReview(reviewRequestDTO.getUserId(), reviewRequestDTO.getDishId()
                , reviewRequestDTO.getRating(), reviewRequestDTO.getComment());

        return reviewMapper.toResponseDTO(savedReview);
    }

    @GetMapping("/dish/{dishId}")
    public List<ReviewResponseDTO> getAllReviewsByDishId(@PathVariable Long dishId) {
        return reviewMapper.toResponseDTOList(reviewService.getAllReviewsByDishId(dishId));
    }
}
