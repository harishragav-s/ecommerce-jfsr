package com.ecommerce.cartservice.dto;

import jakarta.validation.constraints.*;
public class UpdateCartQtyRequest {
    @NotBlank(message = "User id is required")
    private String userId;
    @NotBlank(message = "Product id is required")
    private String productId;
    @NotNull(message = "Quantity is required") @Min(value = 1, message = "Quantity must be at least 1") @Max(value = 100, message = "Quantity can be at most 100")
    private Integer quantity;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
