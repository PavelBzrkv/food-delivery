package com.bzrkv.food_delivery.mapper;

import com.bzrkv.food_delivery.dto.response.CartItemResponseDTO;
import com.bzrkv.food_delivery.dto.response.CartResponseDTO;
import com.bzrkv.food_delivery.model.Cart;
import com.bzrkv.food_delivery.model.CartItem;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface CartMapper {

    // Указываем, что коллекция cartItems из модели переходит в items в DTO
    // А totalPrice вычисляется автоматически в @AfterMapping
    @Mapping(target = "items", source = "cartItems")
    @Mapping(target = "totalPrice", ignore = true)
    CartResponseDTO toResponseDTO(Cart cart);

    @Mapping(target = "dishName", source = "dish.name")
    @Mapping(target = "dishPrice", source = "dish.price")
    CartItemResponseDTO toItemResponseDTO(CartItem cartItem);

    @AfterMapping
    default void calculateTotalPrice(Cart cart, @MappingTarget CartResponseDTO dto) {
        if (cart.getCartItems() == null) {
            dto.setTotalPrice(BigDecimal.ZERO);
            return;
        }
        BigDecimal totalPrice = cart.getCartItems().stream()
                .map(cartItem -> cartItem.getDish().getPrice()
                        .multiply(BigDecimal.valueOf(cartItem.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setTotalPrice(totalPrice);
    }

}
