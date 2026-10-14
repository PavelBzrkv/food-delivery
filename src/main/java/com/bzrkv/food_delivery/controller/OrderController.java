package com.bzrkv.food_delivery.controller;

import com.bzrkv.food_delivery.dto.response.OrderItemResponseDTO;
import com.bzrkv.food_delivery.dto.response.OrderResponseDTO;
import com.bzrkv.food_delivery.model.Order;
import com.bzrkv.food_delivery.model.OrderItem;
import com.bzrkv.food_delivery.model.OrderStatus;
import com.bzrkv.food_delivery.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public OrderResponseDTO createNewOrder(@RequestParam Long userId)  {
        Order savedOrder = orderService.createOrder(userId);
        return mapToResponseDTO(savedOrder);
    }

    @GetMapping("/{id}")
    public OrderResponseDTO getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return mapToResponseDTO(order);
    }

    @GetMapping("/user/{userId}")
    public List<OrderResponseDTO> getOrdersByUserId(@PathVariable Long userId) {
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

    private OrderResponseDTO mapToResponseDTO(Order updateOrder) {
        OrderResponseDTO orderResponseDTO = new OrderResponseDTO();
        orderResponseDTO.setId(updateOrder.getId());
        orderResponseDTO.setOrderStatus(updateOrder.getStatus());
        orderResponseDTO.setLocalDateTime(updateOrder.getCreatedAt());
        orderResponseDTO.setTotalPrice(updateOrder.getTotalPrice());
        orderResponseDTO.setUserId(updateOrder.getUser().getId());
        orderResponseDTO.setUsername(updateOrder.getUser().getUsername());

        List<OrderItemResponseDTO> dtoList = new java.util.ArrayList<>();
        for (OrderItem item : updateOrder.getOrderItems()) {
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
