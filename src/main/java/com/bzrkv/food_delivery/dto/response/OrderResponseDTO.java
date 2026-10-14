package com.bzrkv.food_delivery.dto.response;

import com.bzrkv.food_delivery.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDTO {

    private Long id;

    private OrderStatus orderStatus;

    private LocalDateTime localDateTime;

    private BigDecimal totalPrice;

    private Long userId;

    private String username;

    private List<OrderItemResponseDTO> dtoList;
}
