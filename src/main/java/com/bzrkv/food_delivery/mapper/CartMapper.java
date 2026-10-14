package com.bzrkv.food_delivery.mapper;

import com.bzrkv.food_delivery.dto.response.CartItemResponseDTO;
import com.bzrkv.food_delivery.dto.response.CartResponseDTO;
import com.bzrkv.food_delivery.model.Cart;
import com.bzrkv.food_delivery.model.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {

    // Указываем, что коллекция cartItems из модели переходит в items в DTO
    // А totalPrice мы проигнорируем, так как будем сетить её вручную в контроллере/сервисе
    @Mapping(target = "items", source = "cartItems")
    @Mapping(target = "totalPrice", ignore = true)
    CartResponseDTO toResponseDTO(Cart cart);

    @Mapping(target = "dishName", source = "dish.name")
    @Mapping(target = "dishPrice", source = "dish.price")
    CartItemResponseDTO toItemResponseDTO(CartItem cartItem);


}
