package com.bzrkv.food_delivery.service;

import com.bzrkv.food_delivery.model.Cart;
import com.bzrkv.food_delivery.model.CartItem;
import com.bzrkv.food_delivery.model.Dish;
import com.bzrkv.food_delivery.model.User;
import com.bzrkv.food_delivery.repository.CartItemRepository;
import com.bzrkv.food_delivery.repository.CartRepository;
import com.bzrkv.food_delivery.repository.DishRepository;
import com.bzrkv.food_delivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final DishRepository dishRepository;
    private final UserRepository userRepository;


    public Cart getCartByUserId(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            // Если корзины нет — ищем пользователя
            var user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден с id: " + userId));

            // Создаем для него новую корзину
            Cart newCart = new Cart();
            newCart.setUser(user);

            // Сохраняем её в БД
            return cartRepository.save(newCart);
        });
    }

    // Добавляем блюдо в корзину
    public Cart addDishToCart(Long userId, Long dishId, Integer quantity) {
        Cart userCart = getCartByUserId(userId);
        Dish currentDish = dishRepository.findById(dishId)
                .orElseThrow(()
                        -> new RuntimeException("Блюдо не найдено"));

        Optional<CartItem> existingItem = userCart.getCartItems().stream()
                .filter(item -> item.getDish().getId().equals(dishId))
                .findFirst();

        if (existingItem.isPresent()) {
            // Если нашли — достаем его из Optional и увеличиваем количество
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            // Если НЕ нашли — создаем новый элемент
            CartItem cartItem = new CartItem();
            cartItem.setQuantity(quantity);
            cartItem.setDish(currentDish);
            cartItem.setCart(userCart);

            // И добавляем его в список корзины
            userCart.getCartItems().add(cartItem);
        }
        return cartRepository.save(userCart);
    }

    public void clearCart(Long userId) {
        Cart userCart = getCartByUserId(userId);
        userCart.getCartItems().clear();
        cartRepository.save(userCart);
    }

}
