package com.bzrkv.food_delivery.repository;

import com.bzrkv.food_delivery.model.Dish;
import com.bzrkv.food_delivery.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByDishId(Long dishId);
}
