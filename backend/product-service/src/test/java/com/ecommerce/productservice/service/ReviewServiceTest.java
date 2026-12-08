package com.ecommerce.productservice.service;

import com.ecommerce.productservice.client.OrderClient;
import com.ecommerce.productservice.dto.AddReviewRequest;
import com.ecommerce.productservice.dto.ApiResponse;
import com.ecommerce.productservice.dto.OrderCartItemDto;
import com.ecommerce.productservice.dto.OrderSummaryDto;
import com.ecommerce.productservice.model.Product;
import com.ecommerce.productservice.model.ProductReview;
import com.ecommerce.productservice.repository.ProductRepository;
import com.ecommerce.productservice.repository.ProductReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock ProductRepository productRepository;
    @Mock ProductReviewRepository reviewRepository;
    @Mock OrderClient orderClient;
    @InjectMocks ReviewService reviewService;

    AddReviewRequest request;

    @BeforeEach
    void setUp() {
        request = new AddReviewRequest();
        request.setProductId("p1");
        request.setUserId("u1");
        request.setUserName("john");
        request.setReviewMessage("Great fit");
        request.setReviewValue(4.0);
    }

    private ApiResponse<List<OrderSummaryDto>> ordersWith(String productId) {
        OrderCartItemDto item = new OrderCartItemDto();
        item.setProductId(productId);
        OrderSummaryDto order = new OrderSummaryDto();
        order.setCartItems(List.of(item));
        return ApiResponse.ok(List.of(order));
    }

    private ProductReview review(double value) {
        ProductReview r = new ProductReview();
        r.setReviewValue(value);
        return r;
    }

    @Test
    void cannotReviewProductNotPurchased() {
        when(orderClient.getOrdersByUser("u1")).thenReturn(ordersWith("other"));
        var result = reviewService.addProductReview(request);
        assertThat(result.status).isEqualTo(403);
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void orderServiceOutageIsTreatedAsNotPurchased() {
        when(orderClient.getOrdersByUser("u1")).thenThrow(new RuntimeException("order-service down"));
        assertThat(reviewService.addProductReview(request).status).isEqualTo(403);
    }

    @Test
    void cannotReviewTwice() {
        when(orderClient.getOrdersByUser("u1")).thenReturn(ordersWith("p1"));
        when(reviewRepository.findByProductIdAndUserId("p1", "u1")).thenReturn(Optional.of(new ProductReview()));
        assertThat(reviewService.addProductReview(request).status).isEqualTo(400);
    }

    @Test
    void reviewIsSavedAndAverageRatingUpdated() {
        Product product = new Product();
        when(orderClient.getOrdersByUser("u1")).thenReturn(ordersWith("p1"));
        when(reviewRepository.findByProductIdAndUserId("p1", "u1")).thenReturn(Optional.empty());
        when(reviewRepository.save(any(ProductReview.class))).thenAnswer(i -> i.getArgument(0));
        when(reviewRepository.findByProductId("p1")).thenReturn(List.of(review(4.0), review(5.0)));
        when(productRepository.findById("p1")).thenReturn(Optional.of(product));

        var result = reviewService.addProductReview(request);

        assertThat(result.status).isEqualTo(201);
        assertThat(product.getAverageReview()).isEqualTo(4.5);
        verify(productRepository).save(product);
    }
}
