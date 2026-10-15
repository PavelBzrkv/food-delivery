package com.bzrkv.food_delivery.service;

import com.bzrkv.food_delivery.model.*;
import com.bzrkv.food_delivery.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    private Order testOrder;

    @Mock
    private CartService cartService;

    @BeforeEach
    void setUp() {
        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setStatus(OrderStatus.CREATED);
    }

    @Test
    @DisplayName("Успешная смена статуса заказа с CREATED на COOKING")
    void updateStatus_Success() {
        // Arrange (Настройка): если сервис ищет заказ с ID 1, возвращаем наш testOrder
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        // Act (Действие): вызываем метод смены статуса на готовку
        Order updatedOrder = orderService.updateStatus(1L, OrderStatus.PAID);

        // Assert (Проверка): проверяем, что статус изменился
        assertNotNull(updatedOrder);
        assertEquals(OrderStatus.PAID, updatedOrder.getStatus());

        // Убеждаемся, что репозиторий действительно сохранил изменения в базу 1 раз
        verify(orderRepository).save(testOrder);
    }

    @Test
    @DisplayName("Ошибка при нарушении цепочки статусов")
    void updateStatus_InvalidTransition_ThrowsException() {
        // 1. Arrange: Настрой orderRepository.findById(1L) так, чтобы он возвращал Optional.of(testOrder)
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        // 2. Act & Assert: Вызови assertThrows для проверки выброса ResponseStatusException.class
        // Внутри лямбды вызови orderService.updateStatus(1L, OrderStatus.DELIVERING)
        assertThrows(ResponseStatusException.class,
                () -> orderService.updateStatus(1L, OrderStatus.DELIVERED));

        // 3. Assert: Проверка, что метод save никогда не вызывался
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("Успешное создание заказа из корзины")
    void createOrder_Success() {
        User mockUser = new User();
        Cart mockCart = new Cart();
        mockCart.setUser(mockUser);
        mockCart.setCartItems(new ArrayList<>());

        when(cartService.getCartByUserId(1L)).thenReturn(mockCart);

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocationOnMock
                        -> invocationOnMock.getArgument(0));

        Order createOrder = orderService.createOrder(1L);
        assertNotNull(createOrder);
        assertEquals(OrderStatus.CREATED, createOrder.getStatus());
        assertEquals(BigDecimal.ZERO, createOrder.getTotalPrice());

        verify(cartService, times(1)).clearCart(1L);
        verify(orderRepository, times(1)).save(any(Order.class));

    }

    @Test
    @DisplayName("Успешное создание заказа со счетом стоимости позиций")
    void createOrder_WithItems_CalculateTotalPrice() {
        Cart currentCart = new Cart();

        Dish dishOne = new Dish();
        dishOne.setPrice(new BigDecimal("100.00"));
        Dish dishTwo = new Dish();
        dishTwo.setPrice(new BigDecimal("200.00"));

        CartItem cartItem1 = new CartItem();
        cartItem1.setDish(dishOne);
        cartItem1.setQuantity(2);
        CartItem cartItem2 = new CartItem();
        cartItem2.setDish(dishTwo);
        cartItem2.setQuantity(3);

        currentCart.setCartItems(List.of(cartItem1, cartItem2));

        when(cartService.getCartByUserId(1L)).thenReturn(currentCart);
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        Order createOrder = orderService.createOrder(1L);

        assertNotNull(createOrder);
        //assertEquals(new BigDecimal("800.00"), createOrder.getTotalPrice());
        assertEquals(0, new BigDecimal("800.00").compareTo(createOrder.getTotalPrice()));

        verify(cartService).clearCart(1L);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    @DisplayName("Ошибка при получении заказа по несуществующему ID")
    void getOrderById_ThrowsException_WhenOrderNotFound() {

        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, ()
                        -> orderService.getOrderById(999L));

        assertEquals("Заказ не найден", exception.getMessage());
    }

}
