package com.bzrkv.food_delivery.service;

import com.bzrkv.food_delivery.exception.ResourceNotFoundException;
import com.bzrkv.food_delivery.model.Cart;
import com.bzrkv.food_delivery.model.CartItem;
import com.bzrkv.food_delivery.model.Dish;
import com.bzrkv.food_delivery.model.User;
import com.bzrkv.food_delivery.repository.CartRepository;
import com.bzrkv.food_delivery.repository.DishRepository;
import com.bzrkv.food_delivery.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartServiceTest {
    @Mock
    private CartRepository cartRepository;

    @Mock
    private DishRepository dishRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CartService cartService;

    private User testUser;
    private Dish testDish;
    private Cart testCart;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);

        testCart = new Cart();
        testCart.setUser(testUser);

        testDish = new Dish();
        testDish.setId(2L);
    }

    @Test
    @DisplayName("Возврат существующей корзины по userId без взаимодействия с userRepository")
    void getCartByUserId_Success() {
        when(cartRepository.findByUserId(testUser.getId())).thenReturn(Optional.of(testCart));

        var cart = cartService.getCartByUserId(testUser.getId());

        assertNotNull(cart);
        assertEquals(testCart, cart);

        verifyNoInteractions(userRepository);
    }

    @Test
    @DisplayName("Создание новой корзины, если она отсутствует в БД, но пользователь существует")
    void getCartByUserId_CartDoesNotExist_ShouldCreateAndReturnNewCart() {
        when(cartRepository.findByUserId(testUser.getId())).thenReturn(Optional.empty());
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(cartRepository.save(any(Cart.class))).thenAnswer(
                invocationOnMock -> invocationOnMock.getArgument(0));

        var cart = cartService.getCartByUserId(testUser.getId());

        assertNotNull(cart);
        assertEquals(testUser.getId(), cart.getUser().getId());

        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    @DisplayName("Ошибка,пользователь не существует")
    void getCartByUserId_UserDoesNotExist_ThrowsResourceNotFoundException() {
        when(cartRepository.findByUserId(testUser.getId())).thenReturn(Optional.empty());
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.empty());

        var exception = assertThrows(ResourceNotFoundException.class,
                () -> cartService.getCartByUserId(testUser.getId()));

        assertEquals("Пользователь не найден с id: " + testUser.getId(), exception.getMessage());

        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    @DisplayName("Добавление нового блюда, которого еще нет в корзине")
    void getAddDishToCart_Success() {
        when(cartRepository.findByUserId(testUser.getId())).thenReturn(Optional.of(testCart));
        when(dishRepository.findById(testDish.getId())).thenReturn(Optional.of(testDish));
        when(cartRepository.save(any(Cart.class))).thenAnswer(
                invocationOnMock -> invocationOnMock.getArgument(0));

        var currenrCart = cartService.addDishToCart(testUser.getId(), testDish.getId(), 2);
        var addedItem = currenrCart.getCartItems().get(0);

        assertNotNull(currenrCart);
        assertEquals(1, currenrCart.getCartItems().size());
        assertEquals(testDish.getId(), addedItem.getDish().getId());
        assertEquals(Integer.valueOf(2), addedItem.getQuantity());

        verify(cartRepository, times(1)).save(any(Cart.class));
    }

    @Test
    @DisplayName("Увеличение количества блюда, если оно уже присутствует в корзине")
    void addDishToCart_DishAlreadyInCart_ShouldIncreaseQuantity() {
        CartItem existingItem = new CartItem();
        existingItem.setDish(testDish);
        existingItem.setQuantity(2);
        testCart.getCartItems().add(existingItem);
        existingItem.setCart(testCart);

        when(cartRepository.findByUserId(testUser.getId())).thenReturn(Optional.of(testCart));
        when(dishRepository.findById(testDish.getId())).thenReturn(Optional.of(testDish));
        when(cartRepository.save(any(Cart.class))).thenAnswer(
                invocationOnMock -> invocationOnMock.getArgument(0));

        var currentCart = cartService.addDishToCart(testUser.getId(), testDish.getId(), 3);
        var updatedItem = currentCart.getCartItems().get(0);

        assertEquals(1, currentCart.getCartItems().size());
        assertEquals(Integer.valueOf(5), updatedItem.getQuantity());

        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    @DisplayName("Ошибка при добавлении несуществующего блюда")
    void addDishToCart_DishDoesNotExist_ThrowsResourceNotFoundException() {
        when(cartRepository.findByUserId(testUser.getId())).thenReturn(Optional.of(testCart));
        when(dishRepository.findById(testDish.getId())).thenReturn(Optional.empty());

        var exception = assertThrows(ResourceNotFoundException.class,
                () -> cartService.addDishToCart(testUser.getId(), testDish.getId(), 1));

        assertEquals("Блюдо не найдено", exception.getMessage());

        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    @DisplayName("Успешная очистка всех элементов корзины пользователя")
    void clearCart_CartExists_ShouldClearItemsAndSave() {
        CartItem item = new CartItem();
        testCart.getCartItems().add(item);
        when(cartRepository.findByUserId(testUser.getId())).thenReturn(Optional.of(testCart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(
                invocationOnMock -> invocationOnMock.getArgument(0));

        cartService.clearCart(testUser.getId());

        assertEquals(0 , testCart.getCartItems().size());

        verify(cartRepository).save(any(Cart.class));
    }
}
