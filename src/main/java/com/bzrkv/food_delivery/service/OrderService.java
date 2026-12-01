package com.bzrkv.food_delivery.service;

import com.bzrkv.food_delivery.exception.ResourceNotFoundException;
import com.bzrkv.food_delivery.model.*;
import com.bzrkv.food_delivery.repository.DishRepository;
import com.bzrkv.food_delivery.repository.OrderItemRepository;
import com.bzrkv.food_delivery.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CartService cartService;

    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public Order createOrder(Long userId) {
        Order order = new Order();
        Cart cart = cartService.getCartByUserId(userId);

        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.CREATED);
        order.setUser(cart.getUser());

        if ((cart.getCartItems() != null)) {
            List<OrderItem> items = new ArrayList<>();
            for (CartItem item : cart.getCartItems()) {
                OrderItem orderItem = new OrderItem();
                orderItem.setDish(item.getDish());
                orderItem.setQuantity(item.getQuantity());
                orderItem.setOrder(order);
                items.add(orderItem);
            }
            order.setOrderItems(items);
        }
        // Считаем стоимость на основе привязанных позиций
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            BigDecimal total = BigDecimal.ZERO;
            for (OrderItem item : order.getOrderItems()) {
                BigDecimal price = item.getDish().getPrice();
                BigDecimal quantity = BigDecimal.valueOf(item.getQuantity());
                total = total.add(price.multiply(quantity));
            }
            order.setTotalPrice(total);
        } else {
            // ЕСЛИ СПИСОК ПУСТОЙ — ЖЕСТКО СТАВИМ НУЛЬ:
            order.setTotalPrice(BigDecimal.ZERO);
        }
        Order savedOrder = orderRepository.save(order);
        cartService.clearCart(userId);
        return savedOrder;
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(()
                        -> new ResourceNotFoundException("Заказ не найден"));
    }

    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    @Transactional
    public Order updateStatus(Long orderId, OrderStatus newStatus) {
        // Находим заказ или выбрасываем исключение, если он не найден
        Order order = orderRepository.findById(orderId)
                .orElseThrow(()
                        -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND,
                        "Заказ с ID " + orderId + " не найден"));

        if (newStatus.equals(OrderStatus.PAID)
                && !order.getStatus().equals(OrderStatus.CREATED)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Оплатить можно только созданный заказ!");
        }
        if (newStatus.equals(OrderStatus.DELIVERING)
                && !order.getStatus().equals(OrderStatus.PAID)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Передать в доставку можно только оплаченный заказ!");
        }
        if (newStatus.equals(OrderStatus.DELIVERED)
                && !order.getStatus().equals(OrderStatus.DELIVERING)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Завершить можно только тот заказ, который находится в доставке!");
        }
        if (newStatus.equals(OrderStatus.CREATED)
                && !order.getStatus().equals(OrderStatus.DELIVERED)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Перевести в статус нового можно только уже доставленный заказ!");
        }
        // Устанавливаем новый статус (например: DELIVERING, DELIVERED)
        order.setStatus(newStatus);

        // Благодаря @Transactional изменения сохранятся в базу автоматически,
        // но для наглядности можно вызвать save
        return orderRepository.save(order);
    }
}
