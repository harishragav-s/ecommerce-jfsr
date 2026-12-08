package com.ecommerce.orderservice.controller;

import com.ecommerce.orderservice.dto.UpdateOrderStatusRequest;
import jakarta.validation.Valid;
import com.ecommerce.orderservice.dto.ApiResponse;
import com.ecommerce.orderservice.model.Order;
import com.ecommerce.orderservice.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/get")
    public ApiResponse<List<Order>> getAllOrders() {
        return ApiResponse.ok(orderService.getAllOrders());
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse<Order>> updateOrderStatus(
            @PathVariable String id, @Valid @RequestBody UpdateOrderStatusRequest body) {
        Optional<Order> updated = orderService.updateOrderStatus(id, body.getOrderStatus());
        if (updated.isEmpty()) {
            return ResponseEntity.status(404).body(ApiResponse.fail("Order not found!"));
        }
        return ResponseEntity.ok(ApiResponse.ok("Order status is updated successfully!", updated.get()));
    }
}
