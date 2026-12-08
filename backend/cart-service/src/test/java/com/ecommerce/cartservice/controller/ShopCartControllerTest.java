package com.ecommerce.cartservice.controller;

import com.ecommerce.cartservice.exception.GlobalExceptionHandler;
import com.ecommerce.cartservice.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ShopCartControllerTest {

    @Mock CartService cartService;
    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ShopCartController(cartService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void addToCartRejectsMissingFieldsAndZeroQuantity() throws Exception {
        mockMvc.perform(post("/api/shop/cart/add").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"\",\"quantity\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.userId").value("User id is required"))
                .andExpect(jsonPath("$.data.productId").value("Product id is required"))
                .andExpect(jsonPath("$.data.quantity").value("Quantity must be at least 1"));
        verifyNoInteractions(cartService);
    }

    @Test
    void updateCartRejectsHugeQuantity() throws Exception {
        mockMvc.perform(put("/api/shop/cart/update-cart").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"u1\",\"productId\":\"p1\",\"quantity\":500}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.quantity").value("Quantity can be at most 100"));
    }
}
