package com.bzrkv.food_delivery.controller;

import com.bzrkv.food_delivery.dto.response.OrderItemResponseDTO;
import com.bzrkv.food_delivery.dto.response.OrderResponseDTO;
import com.bzrkv.food_delivery.model.Order;
import com.bzrkv.food_delivery.model.OrderItem;
import com.bzrkv.food_delivery.model.OrderStatus;
import com.bzrkv.food_delivery.security.CustomUserDetails;
import com.bzrkv.food_delivery.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping(value = "/api/orders", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public List<OrderResponseDTO> getAllOrders() {
        List <Order> orders= orderService.getAllOrders();
        return orders.stream().map(order -> mapToResponseDTO(order))
                .toList();
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponseDTO createNewOrder(@AuthenticationPrincipal CustomUserDetails userDetails)  {
        Long userId = userDetails.getUser().getId();
        Order savedOrder = orderService.createOrder(userId);
        return mapToResponseDTO(savedOrder);
    }

    @GetMapping("/{id}")
    public OrderResponseDTO getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return mapToResponseDTO(order);
    }

    @GetMapping("/my")
    public List<OrderResponseDTO> getMyOrders(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails.getUser().getId();
        List<Order> orders = orderService.getOrdersByUserId(userId);
        return orders.stream().map(order -> mapToResponseDTO(order))
                .toList();
    }

    // пример запроса: patch /api/admin/orders/5/status?newStatus=cooking
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponseDTO> changeStatus(@PathVariable Long id,
            @RequestParam OrderStatus newStatus) {
        Order updateOrder = orderService.updateStatus(id, newStatus);

        return ResponseEntity.ok(mapToResponseDTO(updateOrder));
    }

    private OrderResponseDTO mapToResponseDTO(Order currentOrder) {
        OrderResponseDTO orderResponseDTO = new OrderResponseDTO();
        orderResponseDTO.setId(currentOrder.getId());
        orderResponseDTO.setOrderStatus(currentOrder.getStatus());
        orderResponseDTO.setLocalDateTime(currentOrder.getCreatedAt());
        orderResponseDTO.setTotalPrice(currentOrder.getTotalPrice());
        orderResponseDTO.setUserId(currentOrder.getUser().getId());
        orderResponseDTO.setUsername(currentOrder.getUser().getUsername());

        List<OrderItemResponseDTO> dtoList = new ArrayList<>();
        for (OrderItem item : currentOrder.getOrderItems()) {
            OrderItemResponseDTO itemDTO = new OrderItemResponseDTO();
            itemDTO.setId(item.getId());
            itemDTO.setName(item.getDish().getName());
            itemDTO.setPrice(item.getDish().getPrice());
            itemDTO.setQuantity(item.getQuantity());
            dtoList.add(itemDTO);
        }
        orderResponseDTO.setDtoList(dtoList);
        return orderResponseDTO;
    }
}
