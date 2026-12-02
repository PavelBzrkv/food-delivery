package com.bzrkv.food_delivery.controller;

import com.bzrkv.food_delivery.dto.request.CategoryRequestDTO;
import com.bzrkv.food_delivery.dto.response.CategoryResponseDTO;
import com.bzrkv.food_delivery.model.Category;
import com.bzrkv.food_delivery.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/categories", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Tag(name = "Категории", description = "Управление категориями блюд")
public class CategoryController {

    private final CategoryService categoryService;


    @GetMapping
    @SecurityRequirements()
    @Operation(summary = "Получить список всех категорий", description = "Возвращает все доступные категории блюд")
    public List<CategoryResponseDTO> getAllListCategories() {
        return categoryService.getAllCategories().stream()
                .map(category ->
                        new CategoryResponseDTO(category.getId(), category.getName())).toList();
    }

    @PostMapping
    @Operation(summary = "Создать новую категорию", description = "Добавляет новую категорию блюд (доступно только администратору)")
    public CategoryResponseDTO createNewCategory(@Valid @RequestBody CategoryRequestDTO categoryRequestDTO) {

        Category category = new Category();
        category.setName(categoryRequestDTO.getName());

        Category saveCategory = categoryService.createNewCategory(category);
        return new CategoryResponseDTO(saveCategory.getId(), saveCategory.getName());
    }
}
