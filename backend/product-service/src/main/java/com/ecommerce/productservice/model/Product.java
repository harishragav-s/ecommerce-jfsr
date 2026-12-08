package com.ecommerce.productservice.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "products")
public class Product {

    @Id
    private String id;

    /** The React frontend was written for a Mongoose backend and reads `_id`; expose both. */
    public String get_id() {
        return id;
    }

    private String image;
    @NotBlank(message = "Title is required") @Size(max = 150, message = "Title can be at most 150 characters")
    private String title;
    private String description;
    @NotBlank(message = "Category is required")
    private String category;
    @NotBlank(message = "Brand is required")
    private String brand;
    @NotNull(message = "Price is required") @Positive(message = "Price must be above 0")
    private Double price;
    @PositiveOrZero(message = "Sale price cannot be negative")
    private Double salePrice;
    @NotNull(message = "Stock is required") @PositiveOrZero(message = "Stock cannot be negative")
    private Integer totalStock;
    private Double averageReview;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    /** Sale price, when set, must be lower than the regular price. */
    @JsonIgnore
    @AssertTrue(message = "Sale price must be less than price")
    public boolean isSalePriceValid() {
        return salePrice == null || salePrice == 0 || price == null || salePrice < price;
    }
}
