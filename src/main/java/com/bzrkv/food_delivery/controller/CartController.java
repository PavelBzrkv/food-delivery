package com.bzrkv.food_delivery.controller;

import com.bzrkv.food_delivery.dto.request.CartRequestDTO;
import com.bzrkv.food_delivery.dto.response.CartResponseDTO;
import com.bzrkv.food_delivery.mapper.CartMapper;
import com.bzrkv.food_delivery.model.Cart;
import com.bzrkv.food_delivery.security.CustomUserDetails;
import com.bzrkv.food_delivery.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/carts", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Tag(name = "Корзина", description = "Просмотр, добавление товаров и очистка корзины пользователя")
public class CartController {

    private final CartService cartService;
    private final CartMapper cartMapper;

    @GetMapping
    @Operation(summary = "Получить корзину текущего пользователя", description = "Возвращает состав корзины и общую стоимость товаров для авторизованного пользователя")
    public CartResponseDTO getCartByUserId(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails.getUser().getId();
        Cart currentCart = cartService.getCartByUserId(userId);
        return cartMapper.toResponseDTO(currentCart);
    }

    @PostMapping("/add")
    @Operation(summary = "Добавить блюдо в корзину", description = "Добавляет выбранное блюдо в указанном количестве в корзину текущего пользователя")
    public CartResponseDTO addDishToCart(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody CartRequestDTO cartRequestDTO) {
        Long userId = userDetails.getUser().getId();
        Cart updateCart = cartService.addDishToCart(userId, cartRequestDTO.getDishId(), cartRequestDTO.getQuantity());
        return cartMapper.toResponseDTO(updateCart);
    }

    @DeleteMapping("/clear")
    @Operation(summary = "Очистить корзину", description = "Полностью удаляет все позиции из корзины текущего пользователя")
    public void clearingCart(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails.getUser().getId();
        cartService.clearCart(userId);
    }
}
