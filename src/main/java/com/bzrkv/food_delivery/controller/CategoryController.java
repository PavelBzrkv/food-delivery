package com.bzrkv.food_delivery.controller;

import com.bzrkv.food_delivery.dto.request.CategoryRequestDTO;
import com.bzrkv.food_delivery.dto.response.CategoryResponseDTO;
import com.bzrkv.food_delivery.model.Category;
import com.bzrkv.food_delivery.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/categories", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;


    @GetMapping
    public List<CategoryResponseDTO> getAllListCategories() {
        return categoryService.getAllCategories().stream()
                .map(category ->
                        new CategoryResponseDTO(category.getId(), category.getName())).toList();
    }

    @PostMapping
    public CategoryResponseDTO createNewCategory(@Valid @RequestBody CategoryRequestDTO categoryRequestDTO) {

        Category category = new Category();
        category.setName(categoryRequestDTO.getName());

        Category saveCategory = categoryService.createNewCategory(category);
        return new CategoryResponseDTO(saveCategory.getId(), saveCategory.getName());
    }
}
