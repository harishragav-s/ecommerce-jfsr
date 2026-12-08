package com.ecommerce.authservice.dto;

import jakarta.validation.constraints.*;
public class RegisterRequest {
    @NotBlank(message = "User name is required") @Size(min = 3, max = 50, message = "User name must be 3-50 characters")
    private String userName;
    @NotBlank(message = "Email is required") @Email(message = "Enter a valid email address")
    private String email;
    @NotBlank(message = "Password is required") @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
    private String password;

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
