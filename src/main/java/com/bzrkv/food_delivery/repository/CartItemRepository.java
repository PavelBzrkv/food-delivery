package com.bzrkv.food_delivery.repository;

import com.bzrkv.food_delivery.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
}
