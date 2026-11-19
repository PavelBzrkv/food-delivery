package com.bzrkv.food_delivery.controller;

import com.bzrkv.food_delivery.dto.request.CartRequestDTO;
import com.bzrkv.food_delivery.dto.response.CartResponseDTO;
import com.bzrkv.food_delivery.mapper.CartMapper;
import com.bzrkv.food_delivery.model.Cart;
import com.bzrkv.food_delivery.security.CustomUserDetails;
import com.bzrkv.food_delivery.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping(value = "/api/carts", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final CartMapper cartMapper;

    @GetMapping
    public CartResponseDTO getCartByUserId(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails.getUser().getId();
        Cart currentCart = cartService.getCartByUserId(userId);
        return convertToResponseDTO(currentCart);
    }

    @PostMapping("/add")
    public CartResponseDTO addDishToCart(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody CartRequestDTO cartRequestDTO) {
        Long userId = userDetails.getUser().getId();
        Cart updateCart = cartService.addDishToCart(userId, cartRequestDTO.getDishId(), cartRequestDTO.getQuantity());
        return convertToResponseDTO(updateCart);
    }

    @DeleteMapping("/clear")
    public void clearingCart(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails.getUser().getId();
        cartService.clearCart(userId);
    }

    private CartResponseDTO convertToResponseDTO(Cart cart) {
        // Считаем общую стоимость
        BigDecimal totalPrice = cart.getCartItems().stream()
                .map(cartItem -> cartItem.getDish().getPrice()
                        .multiply(BigDecimal.valueOf(cartItem.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // Мапим сущность в DTO
        CartResponseDTO dto = cartMapper.toResponseDTO(cart);
        // Устанавливаем стоимость
        dto.setTotalPrice(totalPrice);
        return dto;
    }

}
