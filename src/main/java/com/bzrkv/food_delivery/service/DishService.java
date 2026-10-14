package com.bzrkv.food_delivery.service;

import com.bzrkv.food_delivery.dto.request.DishRequestDTO;
import com.bzrkv.food_delivery.exception.ResourceNotFoundException;
import com.bzrkv.food_delivery.model.Category;
import com.bzrkv.food_delivery.model.Dish;
import com.bzrkv.food_delivery.repository.CategoryRepository;
import com.bzrkv.food_delivery.repository.DishRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
// Lombok сам создаст конструктор для всех final-полей
@RequiredArgsConstructor
public class DishService {

    private final DishRepository dishRepository;
    private final CategoryRepository categoryRepository;


    public Page<Dish> getAllDishes(Pageable pageable) {
        return dishRepository.findAll(pageable);
    }

    @Transactional
    public Dish createDish(DishRequestDTO dishRequestDTO) {
        Category category = categoryRepository.findById(dishRequestDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Категория не найдена"));

        Dish dish = new Dish();
        dish.setName(dishRequestDTO.getName());
        dish.setDescription(dishRequestDTO.getDescription());
        dish.setPrice(dishRequestDTO.getPrice());
        dish.setImageUrl(dishRequestDTO.getImageUrl());
        dish.setCategory(category);

        return dishRepository.save(dish);
    }

    public Dish getDishById(Long id) {
        // Вернуть само блюдо или выбросить ошибку, если его нет
        return dishRepository.findById(id)
                .orElseThrow(()
                        -> new ResourceNotFoundException("Блюдо не найдено"));
    }

    public Page<Dish> getDishesByCategoryId(Long categoryId, Pageable pageable) {
        return dishRepository.findByCategoryId(categoryId, pageable);
    }
}
