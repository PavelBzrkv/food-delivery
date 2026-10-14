package com.bzrkv.food_delivery.controller;

import com.bzrkv.food_delivery.dto.request.DishRequestDTO;
import com.bzrkv.food_delivery.dto.response.DishResponseDTO;
import com.bzrkv.food_delivery.exception.ResourceNotFoundException;
import com.bzrkv.food_delivery.model.Dish;
import com.bzrkv.food_delivery.service.DishService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/dishes", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
public class DishController {

    private final DishService dishService;

    @GetMapping
    public Page<DishResponseDTO> getAllDishes(@RequestParam(required = false) Long categoryID,
                                              @PageableDefault(size = 10)Pageable pageable) {
        Page<Dish> dishPage;
        if (categoryID != null) {
            dishPage = dishService.getDishesByCategoryId(categoryID, pageable);
        } else {
            dishPage = dishService.getAllDishes(pageable);
        }
        // Преобразуем страницу сущностей Dish в страницу DTO
        return dishPage.map(dish -> new DishResponseDTO(dish.getId(),
                dish.getName(), dish.getDescription(), dish.getPrice(), dish.getImageUrl(),
                dish.getCategory() != null ? dish.getCategory().getName() : "Без категории"));
    }

    @PostMapping
    public DishResponseDTO createDish(@Valid @RequestBody DishRequestDTO dishRequestDTO) {
        Dish savedDish = dishService.createDish(dishRequestDTO);

        return new DishResponseDTO(savedDish.getId(), savedDish.getName(),
                savedDish.getDescription(), savedDish.getPrice(), savedDish.getImageUrl()
                , savedDish.getCategory() != null
                ? savedDish.getCategory().getName() : "Без категории");
    }

    @GetMapping("/{id}")
    public DishResponseDTO getDishById(@PathVariable Long id) {
        Dish dish = dishService.getDishById(id);

        return new DishResponseDTO(dish.getId(), dish.getName()
                , dish.getDescription(), dish.getPrice(), dish.getImageUrl()
                , dish.getCategory() != null ? dish.getCategory().getName() : "Без категории");
    }
}
