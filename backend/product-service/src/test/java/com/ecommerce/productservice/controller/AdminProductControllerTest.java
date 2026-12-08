package com.ecommerce.productservice.controller;

import com.ecommerce.productservice.exception.GlobalExceptionHandler;
import com.ecommerce.productservice.exception.InsufficientStockException;
import com.ecommerce.productservice.model.Product;
import com.ecommerce.productservice.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AdminProductControllerTest {

    @Mock ProductService productService;
    MockMvc mockMvc;

    private static final String VALID = """
            {"title":"Denim Jacket","category":"men","brand":"levi","price":2999,
             "salePrice":2499,"totalStock":10,"image":"https://img/1.jpg"}""";

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new AdminProductController(productService), new InternalProductController(productService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void addProductReturns201ForValidProduct() throws Exception {
        when(productService.addProduct(any(Product.class))).thenAnswer(i -> i.getArgument(0));
        mockMvc.perform(post("/api/admin/products/add").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.title").value("Denim Jacket"))
                .andExpect(jsonPath("$.data.salePriceValid").doesNotExist());
    }

    @Test
    void addProductRejectsMissingTitleAndNegativeValues() throws Exception {
        mockMvc.perform(post("/api/admin/products/add").contentType(MediaType.APPLICATION_JSON).content("""
                        {"category":"men","brand":"levi","price":-5,"totalStock":-1}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.title").value("Title is required"))
                .andExpect(jsonPath("$.data.price").value("Price must be above 0"))
                .andExpect(jsonPath("$.data.totalStock").value("Stock cannot be negative"));
        verifyNoInteractions(productService);
    }

    @Test
    void salePriceMustBeBelowPrice() throws Exception {
        mockMvc.perform(put("/api/admin/products/edit/p1").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID.replace("\"salePrice\":2499", "\"salePrice\":3500")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.salePriceValid").value("Sale price must be less than price"));
    }

    @Test
    void decrementStockReturns400WhenNotEnoughStock() throws Exception {
        when(productService.decrementStock("p1", 5)).thenThrow(new InsufficientStockException("Not enough stock for Denim Jacket (only 2 left)"));
        mockMvc.perform(put("/internal/products/p1/decrement-stock").param("quantity", "5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Not enough stock for Denim Jacket (only 2 left)"));
    }
}
