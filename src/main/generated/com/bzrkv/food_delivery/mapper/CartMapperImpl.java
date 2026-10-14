package com.bzrkv.food_delivery.mapper;

import com.bzrkv.food_delivery.dto.response.CartItemResponseDTO;
import com.bzrkv.food_delivery.dto.response.CartResponseDTO;
import com.bzrkv.food_delivery.model.Cart;
import com.bzrkv.food_delivery.model.CartItem;
import com.bzrkv.food_delivery.model.Dish;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-10-01T20:00:01+0500",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.1 (Oracle Corporation)"
)
@Component
public class CartMapperImpl implements CartMapper {

    @Override
    public CartResponseDTO toResponseDTO(Cart cart) {
        if ( cart == null ) {
            return null;
        }

        CartResponseDTO cartResponseDTO = new CartResponseDTO();

        cartResponseDTO.setItems( cartItemListToCartItemResponseDTOList( cart.getCartItems() ) );
        cartResponseDTO.setId( cart.getId() );

        return cartResponseDTO;
    }

    @Override
    public CartItemResponseDTO toItemResponseDTO(CartItem cartItem) {
        if ( cartItem == null ) {
            return null;
        }

        CartItemResponseDTO cartItemResponseDTO = new CartItemResponseDTO();

        cartItemResponseDTO.setDishName( cartItemDishName( cartItem ) );
        cartItemResponseDTO.setDishPrice( cartItemDishPrice( cartItem ) );
        cartItemResponseDTO.setId( cartItem.getId() );
        cartItemResponseDTO.setQuantity( cartItem.getQuantity() );

        return cartItemResponseDTO;
    }

    protected List<CartItemResponseDTO> cartItemListToCartItemResponseDTOList(List<CartItem> list) {
        if ( list == null ) {
            return null;
        }

        List<CartItemResponseDTO> list1 = new ArrayList<CartItemResponseDTO>( list.size() );
        for ( CartItem cartItem : list ) {
            list1.add( toItemResponseDTO( cartItem ) );
        }

        return list1;
    }

    private String cartItemDishName(CartItem cartItem) {
        Dish dish = cartItem.getDish();
        if ( dish == null ) {
            return null;
        }
        return dish.getName();
    }

    private BigDecimal cartItemDishPrice(CartItem cartItem) {
        Dish dish = cartItem.getDish();
        if ( dish == null ) {
            return null;
        }
        return dish.getPrice();
    }
}
