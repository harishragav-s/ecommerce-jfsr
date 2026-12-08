package com.ecommerce.orderservice.dto;

import jakarta.validation.constraints.*;
public class CapturePaymentRequest {
    private String paymentId;
    private String payerId;
    @NotBlank(message = "Order id is required")
    private String orderId;

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
    public String getPayerId() { return payerId; }
    public void setPayerId(String payerId) { this.payerId = payerId; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
}
