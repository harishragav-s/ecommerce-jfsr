package com.ecommerce.authservice.validation;

import com.ecommerce.authservice.dto.AddressRequest;
import com.ecommerce.authservice.dto.LoginRequest;
import com.ecommerce.authservice.dto.RegisterRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.groups.Default;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class AuthRequestValidationTest {

    static Validator validator;

    @BeforeAll
    static void init() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private static Set<String> invalidFields(Set<? extends ConstraintViolation<?>> violations) {
        return violations.stream().map(v -> v.getPropertyPath().toString()).collect(Collectors.toSet());
    }

    private RegisterRequest register(String name, String email, String password) {
        RegisterRequest r = new RegisterRequest();
        r.setUserName(name);
        r.setEmail(email);
        r.setPassword(password);
        return r;
    }

    private AddressRequest address() {
        AddressRequest a = new AddressRequest();
        a.setUserId("u1");
        a.setAddress("12 MG Road, Indiranagar");
        a.setCity("Bengaluru");
        a.setPincode("560038");
        a.setPhone("9876543210");
        return a;
    }

    @Test
    void validRegisterRequestPasses() {
        assertThat(validator.validate(register("john", "john@test.com", "secret1"))).isEmpty();
    }

    @Test
    void registerRejectsShortNameBadEmailAndShortPassword() {
        var violations = validator.validate(register("jo", "not-an-email", "123"));
        assertThat(invalidFields(violations)).containsExactlyInAnyOrder("userName", "email", "password");
    }

    @Test
    void registerRejectsBlankFields() {
        assertThat(invalidFields(validator.validate(register(" ", "", null))))
                .containsExactlyInAnyOrder("userName", "email", "password");
    }

    @Test
    void loginRequiresEmailAndPassword() {
        LoginRequest login = new LoginRequest();
        login.setEmail("bad");
        assertThat(invalidFields(validator.validate(login))).containsExactlyInAnyOrder("email", "password");
    }

    @Test
    void validAddressPassesOnCreate() {
        assertThat(validator.validate(address(), Default.class, AddressRequest.OnCreate.class)).isEmpty();
    }

    @Test
    void addressRejectsBadPincodeAndPhone() {
        AddressRequest a = address();
        a.setPincode("5600");
        a.setPhone("1234567890");
        assertThat(invalidFields(validator.validate(a))).containsExactlyInAnyOrder("pincode", "phone");
    }

    @Test
    void userIdIsOnlyRequiredWhenCreating() {
        AddressRequest a = address();
        a.setUserId(null);
        assertThat(validator.validate(a)).isEmpty();
        assertThat(invalidFields(validator.validate(a, Default.class, AddressRequest.OnCreate.class)))
                .containsExactly("userId");
    }
}
