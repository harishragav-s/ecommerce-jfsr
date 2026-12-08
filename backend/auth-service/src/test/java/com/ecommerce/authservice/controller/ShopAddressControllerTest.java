package com.ecommerce.authservice.controller;

import com.ecommerce.authservice.dto.AddressRequest;
import com.ecommerce.authservice.exception.GlobalExceptionHandler;
import com.ecommerce.authservice.model.Address;
import com.ecommerce.authservice.service.AddressService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ShopAddressControllerTest {

    @Mock AddressService addressService;
    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ShopAddressController(addressService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void addAddressReturns201ForValidBody() throws Exception {
        when(addressService.addAddress(any(AddressRequest.class))).thenReturn(new Address());
        mockMvc.perform(post("/api/shop/address/add").contentType(MediaType.APPLICATION_JSON).content("""
                        {"userId":"u1","address":"12 MG Road, Indiranagar","city":"Bengaluru",
                         "pincode":"560038","phone":"9876543210","notes":"No notes"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void addAddressReturns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/shop/address/add").contentType(MediaType.APPLICATION_JSON).content("""
                        {"address":"12 MG Road","city":"Bengaluru","pincode":"12","phone":"9876543210"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data.userId").value("User id is required"))
                .andExpect(jsonPath("$.data.pincode").value("Pincode must be 6 digits"));
        verifyNoInteractions(addressService);
    }

    @Test
    void editAddressDoesNotNeedUserIdInBody() throws Exception {
        when(addressService.editAddress(eq("u1"), eq("a1"), any())).thenReturn(java.util.Optional.of(new Address()));
        mockMvc.perform(put("/api/shop/address/update/u1/a1").contentType(MediaType.APPLICATION_JSON).content("""
                        {"address":"12 MG Road, Indiranagar","city":"Bengaluru","pincode":"560038","phone":"9876543210"}"""))
                .andExpect(status().isOk());
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mockMvc.perform(post("/api/shop/address/add").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body is missing or malformed"));
    }
}
