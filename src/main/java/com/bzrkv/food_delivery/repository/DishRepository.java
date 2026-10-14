package com.bzrkv.food_delivery.repository;

import com.bzrkv.food_delivery.model.Dish;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DishRepository extends JpaRepository<Dish, Long> {

    // Spring Data сам перестроит запрос с учетом пагинации
    public Page<Dish> findByCategoryId(Long categoryId, Pageable pageable);
}
