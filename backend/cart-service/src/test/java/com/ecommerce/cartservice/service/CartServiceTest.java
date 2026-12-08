package com.ecommerce.cartservice.service;

import com.ecommerce.cartservice.client.ProductClient;
import com.ecommerce.cartservice.dto.ApiResponse;
import com.ecommerce.cartservice.dto.CartResponse;
import com.ecommerce.cartservice.dto.ProductDto;
import com.ecommerce.cartservice.model.Cart;
import com.ecommerce.cartservice.repository.CartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock CartRepository cartRepository;
    @Mock ProductClient productClient;
    @InjectMocks CartService cartService;

    private ProductDto product(String id) {
        ProductDto p = new ProductDto();
        p.setId(id);
        p.setTitle("Shirt " + id);
        p.setPrice(999.0);
        return p;
    }

    private Cart cart(Cart.CartItem... items) {
        Cart c = new Cart();
        c.setId("c1");
        c.setUserId("u1");
        c.setItems(new ArrayList<>(List.of(items)));
        return c;
    }

    @Test
    void addToCartRejectsZeroQuantity() {
        var result = cartService.addToCart("u1", "p1", 0);
        assertThat(result.status).isEqualTo(400);
        verifyNoInteractions(cartRepository);
    }

    @Test
    void addToCartReturns404WhenProductMissing() {
        when(productClient.getProduct("p1")).thenReturn(ApiResponse.fail("not found"));
        assertThat(cartService.addToCart("u1", "p1", 1).status).isEqualTo(404);
    }

    @Test
    void addToCartTreatsProductServiceOutageAsMissingProduct() {
        when(productClient.getProduct("p1")).thenThrow(new RuntimeException("connection refused"));
        assertThat(cartService.addToCart("u1", "p1", 1).status).isEqualTo(404);
    }

    @Test
    void addToCartCreatesNewCart() {
        when(productClient.getProduct("p1")).thenReturn(ApiResponse.ok(product("p1")));
        when(cartRepository.findByUserId("u1")).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenAnswer(i -> i.getArgument(0));

        var result = cartService.addToCart("u1", "p1", 2);

        assertThat(result.success).isTrue();
        CartResponse data = result.data;
        assertThat(data.getItems()).hasSize(1);
        assertThat(data.getItems().get(0).getQuantity()).isEqualTo(2);
    }

    @Test
    void addToCartIncreasesQuantityOfExistingItem() {
        when(productClient.getProduct("p1")).thenReturn(ApiResponse.ok(product("p1")));
        when(cartRepository.findByUserId("u1")).thenReturn(Optional.of(cart(new Cart.CartItem("p1", 1))));
        when(cartRepository.save(any(Cart.class))).thenAnswer(i -> i.getArgument(0));

        var result = cartService.addToCart("u1", "p1", 3);

        assertThat(result.data.getItems()).hasSize(1);
        assertThat(result.data.getItems().get(0).getQuantity()).isEqualTo(4);
    }

    @Test
    void updateQuantityReturns404WhenItemNotInCart() {
        when(cartRepository.findByUserId("u1")).thenReturn(Optional.of(cart(new Cart.CartItem("p1", 1))));
        assertThat(cartService.updateCartItemQty("u1", "p2", 5).status).isEqualTo(404);
        verify(cartRepository, never()).save(any());
    }

    @Test
    void deleteCartItemRemovesOnlyThatProduct() {
        when(cartRepository.findByUserId("u1"))
                .thenReturn(Optional.of(cart(new Cart.CartItem("p1", 1), new Cart.CartItem("p2", 1))));
        when(cartRepository.save(any(Cart.class))).thenAnswer(i -> i.getArgument(0));
        when(productClient.getProduct("p2")).thenReturn(ApiResponse.ok(product("p2")));

        var result = cartService.deleteCartItem("u1", "p1");

        assertThat(result.data.getItems()).extracting("productId").containsExactly("p2");
    }

    @Test
    void fetchCartDropsProductsThatNoLongerExist() {
        Cart c = cart(new Cart.CartItem("p1", 1), new Cart.CartItem("gone", 1));
        when(cartRepository.findByUserId("u1")).thenReturn(Optional.of(c));
        when(productClient.getProduct("p1")).thenReturn(ApiResponse.ok(product("p1")));
        when(productClient.getProduct("gone")).thenReturn(ApiResponse.fail("not found"));

        var result = cartService.fetchCartItems("u1");

        assertThat(result.data.getItems()).hasSize(1);
        verify(cartRepository).save(c);
    }
}
