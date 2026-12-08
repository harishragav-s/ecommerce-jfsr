package com.ecommerce.productservice.dto;

import jakarta.validation.constraints.*;
public class AddReviewRequest {
    @NotBlank(message = "Product id is required")
    private String productId;
    @NotBlank(message = "User id is required")
    private String userId;
    @NotBlank(message = "User name is required")
    private String userName;
    @NotBlank(message = "Review message is required") @Size(max = 1000, message = "Review can be at most 1000 characters")
    private String reviewMessage;
    @NotNull(message = "Rating is required") @DecimalMin(value = "1", message = "Rating must be between 1 and 5") @DecimalMax(value = "5", message = "Rating must be between 1 and 5")
    private Double reviewValue;

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getReviewMessage() { return reviewMessage; }
    public void setReviewMessage(String reviewMessage) { this.reviewMessage = reviewMessage; }
    public Double getReviewValue() { return reviewValue; }
    public void setReviewValue(Double reviewValue) { this.reviewValue = reviewValue; }
}
