package com.bzrkv.food_delivery.mapper;

import com.bzrkv.food_delivery.dto.response.OrderItemResponseDTO;
import com.bzrkv.food_delivery.dto.response.OrderResponseDTO;
import com.bzrkv.food_delivery.model.Order;
import com.bzrkv.food_delivery.model.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

//    default OrderResponseDTO mapToResponseDTO(Order currentOrder) {
//        OrderResponseDTO orderResponseDTO = new OrderResponseDTO();
//        orderResponseDTO.setId(currentOrder.getId());
//        orderResponseDTO.setOrderStatus(currentOrder.getStatus());
//        orderResponseDTO.setLocalDateTime(currentOrder.getCreatedAt());
//        orderResponseDTO.setTotalPrice(currentOrder.getTotalPrice());
//        orderResponseDTO.setUserId(currentOrder.getUser().getId());
//        orderResponseDTO.setUsername(currentOrder.getUser().getUsername());
//
//        List<OrderItemResponseDTO> dtoList = new ArrayList<>();
//        for (OrderItem item : currentOrder.getOrderItems()) {
//            OrderItemResponseDTO itemDTO = new OrderItemResponseDTO();
//            itemDTO.setId(item.getId());
//            itemDTO.setName(item.getDish().getName());
//            itemDTO.setPrice(item.getDish().getPrice());
//            itemDTO.setQuantity(item.getQuantity());
//            dtoList.add(itemDTO);
//        }
//        orderResponseDTO.setDtoList(dtoList);
//        return orderResponseDTO;
//    }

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
