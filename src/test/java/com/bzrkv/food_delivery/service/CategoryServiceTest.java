package com.bzrkv.food_delivery.service;

import com.bzrkv.food_delivery.model.Category;
import com.bzrkv.food_delivery.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {
    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    private Category pizzaCategory;
    private Category dessertCategory;

    @BeforeEach
    void setCategory(){
        pizzaCategory = new Category();
        pizzaCategory.setName("Пицца");

        dessertCategory = new Category();
        dessertCategory.setName("Десерты");
    }

    @Test
    @DisplayName("Проверка возврата всех категорий")
    void getCategory_ListAll() {
        List<Category> list = List.of(pizzaCategory, dessertCategory);

        when(categoryRepository.findAll()).thenReturn(list);

        var result = categoryService.getAllCategories();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Пицца", result.get(0).getName());
        assertEquals("Десерты", result.get(1).getName());

        verify(categoryRepository).findAll();
    }

    @Test
    @DisplayName("Проверка что категории пусты")
    void getCategoryIsEmpty_ListAll() {
        when(categoryRepository.findAll()).thenReturn(Collections.emptyList());

        var result = categoryService.getAllCategories();

        assertTrue(result.isEmpty());

        verify(categoryRepository).findAll();
    }

    @Test
    @DisplayName("Проверка поиска по Id")
    void getCategoryById_ReturnsCategory_WhenFound() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(pizzaCategory));

        var result = categoryService.getCategoryById(1L);

        assertNotNull(result);
        assertEquals(pizzaCategory.getName(), result.getName());

        verify(categoryRepository).findById(1L);
    }

    @Test
    @DisplayName("Ошибка при поиске несуществующей категории ")
    void getCategoryById_ThrowsException_WhenNotFound() {
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        var exception = assertThrows(RuntimeException.class,
                () -> categoryService.getCategoryById(999L));

        assertEquals("Категория не найдена", exception.getMessage());

        verify(categoryRepository).findById(999L);
    }

    @Test
    @DisplayName("Успешное создание категории")
    void createNewCategory_Success() {
        Category newCategory = new Category();
        newCategory.setName("Суши");

        when(categoryRepository.save(any(Category.class))).
                thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        var savedCategory = categoryService.createNewCategory(newCategory);

        assertNotNull(savedCategory);
        assertEquals(newCategory.getName(), savedCategory.getName());

        verify(categoryRepository).save(any(Category.class));

    }
}
