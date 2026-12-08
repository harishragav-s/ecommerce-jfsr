package com.ecommerce.orderservice.validation;

import com.ecommerce.orderservice.dto.CapturePaymentRequest;
import com.ecommerce.orderservice.dto.CreateOrderRequest;
import com.ecommerce.orderservice.dto.UpdateOrderStatusRequest;
import com.ecommerce.orderservice.model.Order;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class OrderRequestValidationTest {

    static Validator validator;

    @BeforeAll
    static void init() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private static Set<String> invalidFields(Set<? extends ConstraintViolation<?>> violations) {
        return violations.stream().map(v -> v.getPropertyPath().toString()).collect(Collectors.toSet());
    }

    private CreateOrderRequest validOrder() {
        Order.OrderCartItem item = new Order.OrderCartItem();
        item.setProductId("p1");
        item.setQuantity(1);
        Order.OrderAddressInfo address = new Order.OrderAddressInfo();
        address.setAddress("12 MG Road");
        address.setCity("Bengaluru");
        address.setPincode("560038");
        CreateOrderRequest r = new CreateOrderRequest();
        r.setUserId("u1");
        r.setCartItems(List.of(item));
        r.setAddressInfo(address);
        r.setPaymentMethod("paypal");
        r.setTotalAmount(999.0);
        return r;
    }

    @Test
    void validOrderPasses() {
        assertThat(validator.validate(validOrder())).isEmpty();
    }

    @Test
    void orderNeedsItemsAddressPaymentMethodAndPositiveTotal() {
        CreateOrderRequest r = validOrder();
        r.setCartItems(List.of());
        r.setAddressInfo(null);
        r.setPaymentMethod(" ");
        r.setTotalAmount(0.0);
        assertThat(invalidFields(validator.validate(r)))
                .containsExactlyInAnyOrder("cartItems", "addressInfo", "paymentMethod", "totalAmount");
    }

    @Test
    void nestedItemsAndAddressAreValidated() {
        CreateOrderRequest r = validOrder();
        r.getCartItems().get(0).setQuantity(0);
        r.getAddressInfo().setCity("");
        assertThat(invalidFields(validator.validate(r)))
                .containsExactlyInAnyOrder("cartItems[0].quantity", "addressInfo.city");
    }

    @Test
    void captureNeedsOrderId() {
        assertThat(invalidFields(validator.validate(new CapturePaymentRequest()))).containsExactly("orderId");
    }

    @Test
    void orderStatusMustBeAKnownValue() {
        UpdateOrderStatusRequest ok = new UpdateOrderStatusRequest();
        ok.setOrderStatus("delivered");
        UpdateOrderStatusRequest bad = new UpdateOrderStatusRequest();
        bad.setOrderStatus("lost-in-space");
        assertThat(validator.validate(ok)).isEmpty();
        assertThat(invalidFields(validator.validate(bad))).containsExactly("orderStatus");
    }
}
