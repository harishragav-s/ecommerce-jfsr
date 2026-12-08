package com.ecommerce.orderservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UpdateOrderStatusRequest {

    @NotBlank(message = "Order status is required")
    @Pattern(regexp = "pending|confirmed|inProcess|inShipping|delivered|rejected",
            message = "Order status must be one of: pending, confirmed, inProcess, inShipping, delivered, rejected")
    private String orderStatus;

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
}
