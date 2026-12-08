package com.ecommerce.productservice.service;

import com.ecommerce.productservice.dto.AddFeatureRequest;
import com.ecommerce.productservice.dto.AddReviewRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class ProductValidationTest {

    static Validator validator;

    @BeforeAll
    static void init() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private static Set<String> invalidFields(Set<? extends ConstraintViolation<?>> violations) {
        return violations.stream().map(v -> v.getPropertyPath().toString()).collect(Collectors.toSet());
    }

    private AddReviewRequest review(double value, String message) {
        AddReviewRequest r = new AddReviewRequest();
        r.setProductId("p1");
        r.setUserId("u1");
        r.setUserName("john");
        r.setReviewMessage(message);
        r.setReviewValue(value);
        return r;
    }

    @Test
    void validReviewPasses() {
        assertThat(validator.validate(review(5, "Great"))).isEmpty();
    }

    @Test
    void ratingMustBeBetweenOneAndFive() {
        assertThat(invalidFields(validator.validate(review(0, "Bad")))).containsExactly("reviewValue");
        assertThat(invalidFields(validator.validate(review(6, "Too good")))).containsExactly("reviewValue");
    }

    @Test
    void reviewMessageIsRequired() {
        assertThat(invalidFields(validator.validate(review(4, " ")))).containsExactly("reviewMessage");
    }

    @Test
    void featureImageIsRequired() {
        assertThat(invalidFields(validator.validate(new AddFeatureRequest()))).containsExactly("image");
    }
}
