package com.ecommerce.authservice.dto;

import jakarta.validation.constraints.*;
public class AddressRequest {

    /** Validation group for fields only required when creating an address (edit takes userId from the path). */
    public interface OnCreate {}

    @NotBlank(groups = AddressRequest.OnCreate.class, message = "User id is required")
    private String userId;
    @NotBlank(message = "Address is required") @Size(min = 5, max = 200, message = "Address must be 5-200 characters")
    private String address;
    @NotBlank(message = "City is required")
    private String city;
    @NotBlank(message = "Pincode is required") @Pattern(regexp = "\\d{6}", message = "Pincode must be 6 digits")
    private String pincode;
    @NotBlank(message = "Phone is required") @Pattern(regexp = "[6-9]\\d{9}", message = "Enter a valid 10-digit mobile number")
    private String phone;
    @Size(max = 200, message = "Notes can be at most 200 characters")
    private String notes;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
