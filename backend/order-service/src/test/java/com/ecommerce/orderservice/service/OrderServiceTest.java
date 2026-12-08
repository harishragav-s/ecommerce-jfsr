package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.CartClient;
import com.ecommerce.orderservice.client.ProductClient;
import com.ecommerce.orderservice.dto.ApiResponse;
import com.ecommerce.orderservice.dto.CapturePaymentRequest;
import com.ecommerce.orderservice.dto.CreateOrderRequest;
import com.ecommerce.orderservice.dto.ProductDto;
import com.ecommerce.orderservice.model.Order;
import com.ecommerce.orderservice.repository.OrderRepository;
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
class OrderServiceTest {

    @Mock OrderRepository orderRepository;
    @Mock PaypalService paypalService;
    @Mock ProductClient productClient;
    @Mock CartClient cartClient;
    @InjectMocks OrderService orderService;

    private Order.OrderCartItem item(String productId, int qty) {
        Order.OrderCartItem i = new Order.OrderCartItem();
        i.setProductId(productId);
        i.setTitle("Item " + productId);
        i.setQuantity(qty);
        return i;
    }

    private Order order(String paymentMethod) {
        Order o = new Order();
        o.setId("o1");
        o.setCartId("c1");
        o.setPaymentMethod(paymentMethod);
        o.setCartItems(List.of(item("p1", 2)));
        return o;
    }

    private CapturePaymentRequest capture() {
        CapturePaymentRequest r = new CapturePaymentRequest();
        r.setOrderId("o1");
        r.setPaymentId("PAY-1");
        r.setPayerId("PAYER-1");
        return r;
    }

    @Test
    void createOrderSavesAndReturnsApprovalUrl() {
        CreateOrderRequest req = new CreateOrderRequest();
        req.setUserId("u1");
        req.setCartItems(List.of(item("p1", 1)));
        req.setTotalAmount(999.0);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> {
            Order o = i.getArgument(0);
            o.setId("o1");
            return o;
        });
        when(paypalService.createApprovalUrl("o1")).thenReturn("http://localhost/return?token=o1");

        var result = orderService.createOrder(req);

        assertThat(result.orderId).isEqualTo("o1");
        assertThat(result.approvalURL).endsWith("token=o1");
    }

    @Test
    void captureReturns404ForUnknownOrder() {
        when(orderRepository.findById("o1")).thenReturn(Optional.empty());
        assertThat(orderService.capturePayment(capture()).status).isEqualTo(404);
    }

    @Test
    void captureConfirmsPaidOrderAndClearsCart() {
        when(orderRepository.findById("o1")).thenReturn(Optional.of(order("paypal")));
        when(productClient.decrementStock("p1", 2)).thenReturn(ApiResponse.ok(new ProductDto()));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        var result = orderService.capturePayment(capture());

        assertThat(result.success).isTrue();
        assertThat(result.order.getOrderStatus()).isEqualTo("confirmed");
        assertThat(result.order.getPaymentStatus()).isEqualTo("paid");
        verify(cartClient).deleteCartById("c1");
    }

    @Test
    void cashOnDeliveryStaysPaymentPending() {
        when(orderRepository.findById("o1")).thenReturn(Optional.of(order("cod")));
        when(productClient.decrementStock("p1", 2)).thenReturn(ApiResponse.ok(new ProductDto()));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        assertThat(orderService.capturePayment(capture()).order.getPaymentStatus()).isEqualTo("pending");
    }

    @Test
    void captureFailsWhenStockCannotBeReduced() {
        when(orderRepository.findById("o1")).thenReturn(Optional.of(order("paypal")));
        when(productClient.decrementStock("p1", 2)).thenThrow(new RuntimeException("400 Not enough stock"));

        var result = orderService.capturePayment(capture());

        assertThat(result.success).isFalse();
        assertThat(result.message).contains("Not enough stock");
        verify(orderRepository, never()).save(any());
        verifyNoInteractions(cartClient);
    }

    @Test
    void orderIsStillConfirmedWhenCartCleanupFails() {
        when(orderRepository.findById("o1")).thenReturn(Optional.of(order("paypal")));
        when(productClient.decrementStock("p1", 2)).thenReturn(ApiResponse.ok(new ProductDto()));
        doThrow(new RuntimeException("cart-service down")).when(cartClient).deleteCartById("c1");
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        assertThat(orderService.capturePayment(capture()).success).isTrue();
    }

    @Test
    void updateOrderStatusSetsStatusAndTimestamp() {
        when(orderRepository.findById("o1")).thenReturn(Optional.of(order("paypal")));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

        Order updated = orderService.updateOrderStatus("o1", "inShipping").orElseThrow();

        assertThat(updated.getOrderStatus()).isEqualTo("inShipping");
        assertThat(updated.getOrderUpdateDate()).isNotNull();
    }
}
