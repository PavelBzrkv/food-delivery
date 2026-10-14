package com.bzrkv.food_delivery.service;

import com.bzrkv.food_delivery.model.Category;
import com.bzrkv.food_delivery.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(()
                        -> new RuntimeException("Категория не найдена"));
    }

    public Category createNewCategory(Category category) {
        return categoryRepository.save(category);
    }
}
