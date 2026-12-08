package com.ecommerce.productservice.dto;

import jakarta.validation.constraints.*;
public class AddFeatureRequest {
    @NotBlank(message = "Image URL is required")
    private String image;
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
}
