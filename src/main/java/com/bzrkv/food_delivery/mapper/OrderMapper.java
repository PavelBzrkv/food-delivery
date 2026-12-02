package com.bzrkv.food_delivery.mapper;

import com.bzrkv.food_delivery.dto.response.OrderItemResponseDTO;
import com.bzrkv.food_delivery.dto.response.OrderResponseDTO;
import com.bzrkv.food_delivery.model.Order;
import com.bzrkv.food_delivery.model.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "orderStatus", source = "status")
    @Mapping(target = "localDateTime", source = "createdAt")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "dtoList", source = "orderItems")
    OrderResponseDTO mapToResponseDTO(Order currentOrder);

    @Mapping(target = "name", source = "dish.name")
    @Mapping(target = "price", source = "dish.price")
    OrderItemResponseDTO toItemDTO(OrderItem item);
}
