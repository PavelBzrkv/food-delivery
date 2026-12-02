package com.bzrkv.food_delivery.controller;

import com.bzrkv.food_delivery.dto.response.OrderResponseDTO;
import com.bzrkv.food_delivery.mapper.OrderMapper;
import com.bzrkv.food_delivery.model.Order;
import com.bzrkv.food_delivery.model.OrderStatus;
import com.bzrkv.food_delivery.security.CustomUserDetails;
import com.bzrkv.food_delivery.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/orders", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
@Tag(name = "Заказы", description = "Оформление заказов и смена их статусов")
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    @GetMapping
    @Operation(summary = "Получить список всех заказов", description = "Возвращает все заказы в системе (доступно только администратору)")
    public List<OrderResponseDTO> getAllOrders() {
        List <Order> orders= orderService.getAllOrders();
        return orders.stream().map(order -> orderMapper.mapToResponseDTO(order))
                .toList();
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Оформить новый заказ", description = "Создаёт заказ из текущей корзины авторизованного пользователя и очищает корзину")
    public OrderResponseDTO createNewOrder(@AuthenticationPrincipal CustomUserDetails userDetails)  {
        Long userId = userDetails.getUser().getId();
        Order savedOrder = orderService.createOrder(userId);
        return orderMapper.mapToResponseDTO(savedOrder);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить заказ по ID", description = "Возвращает подробную информацию о конкретном заказе и его составе")
    public OrderResponseDTO getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return orderMapper.mapToResponseDTO(order);
    }

    @GetMapping("/my")
    @Operation(summary = "Получить мои заказы", description = "Возвращает историю всех заказов текущего авторизованного пользователя")
    public List<OrderResponseDTO> getMyOrders(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails.getUser().getId();
        List<Order> orders = orderService.getOrdersByUserId(userId);
        return orders.stream().map(order -> orderMapper.mapToResponseDTO(order))
                .toList();
    }

    // пример запроса: patch /api/admin/orders/5/status?newStatus=cooking
    @PatchMapping("/{id}/status")
    @Operation(summary = "Изменить статус заказа", description = "Обновляет статус выполнения заказа (доступно только администратору)")
    public ResponseEntity<OrderResponseDTO> changeStatus(@PathVariable Long id,
            @RequestParam OrderStatus newStatus) {
        Order updateOrder = orderService.updateStatus(id, newStatus);

        return ResponseEntity.ok(orderMapper.mapToResponseDTO(updateOrder));
    }
}
