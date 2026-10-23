package com.bzrkv.food_delivery.service;

import com.bzrkv.food_delivery.dto.request.DishRequestDTO;
import com.bzrkv.food_delivery.exception.ResourceNotFoundException;
import com.bzrkv.food_delivery.model.Category;
import com.bzrkv.food_delivery.model.Dish;
import com.bzrkv.food_delivery.repository.CategoryRepository;
import com.bzrkv.food_delivery.repository.DishRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DishServiceTest {

    @Mock
    private DishRepository dishRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @InjectMocks
    private DishService dishService;

    private Dish dish;
    private DishRequestDTO testDishDto;
    private Category category;

    @BeforeEach
    void setUp() {
        testDishDto = new DishRequestDTO();
        testDishDto.setName("Суши");
        testDishDto.setCategoryId(1L);

        dish = new Dish();
        dish.setId(1L);
        dish.setName("Цезарь");
        dish.setCategory(category);

        category = new Category();
        category.setId(1L);
    }

    @Test
    @DisplayName("Исключение, если категория не найдена")
    void createDish_ThrowsException_ThanCategoryIsNotFound() {
        when(categoryRepository.findById(testDishDto.getCategoryId())).thenReturn(Optional.empty());

        var exception = assertThrows(ResourceNotFoundException.class,
                () -> dishService.createDish(testDishDto));

        assertEquals("Категория не найдена", exception.getMessage());

        verifyNoInteractions(dishRepository);
    }

    @Test
    @DisplayName("Успешное создание блюда, когда категория найдена")
    void createDish_Success() {
        Category mockCategory = new Category();
        mockCategory.setId(testDishDto.getCategoryId());
        when(categoryRepository.findById(testDishDto.getCategoryId())).
                thenReturn(Optional.of(mockCategory));
        when(dishRepository.save(any(Dish.class))).
                thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        var newCreateDish = dishService.createDish(testDishDto);

        assertNotNull(newCreateDish);
        assertEquals(testDishDto.getName(), newCreateDish.getName());
        assertEquals(testDishDto.getCategoryId(), newCreateDish.getCategory().getId());

        verify(dishRepository).save(any(Dish.class));
    }

    @Test
    @DisplayName("Блюдо успешно найдено")
    void getDishById_Success() {
        when(dishRepository.findById(dish.getId())).thenReturn(Optional.of(dish));

        var currentDish = dishService.getDishById(dish.getId());

        assertNotNull(currentDish);
        assertEquals(dish.getId(), currentDish.getId());
        assertEquals(dish.getName(), currentDish.getName());

        verify(dishRepository).findById(anyLong());
    }

    @Test
    @DisplayName("Исключение, если блюдо не найдено")
    void getDishById_ThrowsResourceNotFoundException() {
        when(dishRepository.findById(dish.getId())).thenReturn(Optional.empty());

        var exception = assertThrows(ResourceNotFoundException.class,
                () -> dishService.getDishById(dish.getId()));

        assertEquals("Блюдо не найдено", exception.getMessage());

        verify(dishRepository).findById(anyLong());
    }

    @Test
    @DisplayName("Успешное получение страницы блюд по ID категории")
    void getDishesByCategoryId_Success() {
        Long categoryId = category.getId();
        Pageable pageable = PageRequest.of(0, 10);
        List<Dish> dishList = List.of(dish);
        Page<Dish> mockPage = new PageImpl<>(dishList);

        when(dishRepository.findByCategoryId(eq(categoryId),
                any(Pageable.class))).thenReturn(mockPage);

        var currentPageDishes =
                dishService.getDishesByCategoryId(categoryId, pageable);

        assertNotNull(currentPageDishes);
        assertEquals(dishList.size(), currentPageDishes.getContent().size());

        verify(dishRepository).findByCategoryId(anyLong(), any(Pageable.class));
    }
}
