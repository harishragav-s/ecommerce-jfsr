package com.ecommerce.authservice.service;

import com.ecommerce.authservice.dto.AddressRequest;
import com.ecommerce.authservice.model.Address;
import com.ecommerce.authservice.repository.AddressRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddressServiceTest {

    @Mock AddressRepository addressRepository;
    @InjectMocks AddressService addressService;

    AddressRequest request;

    @BeforeEach
    void setUp() {
        request = new AddressRequest();
        request.setUserId("u1");
        request.setAddress("12 MG Road, Indiranagar");
        request.setCity("Bengaluru");
        request.setPincode("560038");
        request.setPhone("9876543210");
        request.setNotes("Near metro");
    }

    @Test
    void addAddressCopiesAllFieldsAndSaves() {
        when(addressRepository.save(any(Address.class))).thenAnswer(i -> i.getArgument(0));
        Address saved = addressService.addAddress(request);
        assertThat(saved.getUserId()).isEqualTo("u1");
        assertThat(saved.getCity()).isEqualTo("Bengaluru");
        assertThat(saved.getPincode()).isEqualTo("560038");
        assertThat(saved.getNotes()).isEqualTo("Near metro");
    }

    @Test
    void editAddressOnlyChangesProvidedFields() {
        Address existing = new Address();
        existing.setCity("Chennai");
        existing.setPhone("9000000000");
        when(addressRepository.findByIdAndUserId("a1", "u1")).thenReturn(Optional.of(existing));
        when(addressRepository.save(any(Address.class))).thenAnswer(i -> i.getArgument(0));

        AddressRequest update = new AddressRequest();
        update.setCity("Mumbai");
        Address saved = addressService.editAddress("u1", "a1", update).orElseThrow();

        assertThat(saved.getCity()).isEqualTo("Mumbai");
        assertThat(saved.getPhone()).isEqualTo("9000000000");
    }

    @Test
    void editAddressReturnsEmptyForSomeoneElsesAddress() {
        when(addressRepository.findByIdAndUserId("a1", "other")).thenReturn(Optional.empty());
        assertThat(addressService.editAddress("other", "a1", request)).isEmpty();
        verify(addressRepository, never()).save(any());
    }

    @Test
    void deleteAddressReturnsFalseWhenMissing() {
        when(addressRepository.findByIdAndUserId("a1", "u1")).thenReturn(Optional.empty());
        assertThat(addressService.deleteAddress("u1", "a1")).isFalse();
        verify(addressRepository, never()).deleteByIdAndUserId(any(), any());
    }

    @Test
    void deleteAddressDeletesWhenPresent() {
        when(addressRepository.findByIdAndUserId("a1", "u1")).thenReturn(Optional.of(new Address()));
        assertThat(addressService.deleteAddress("u1", "a1")).isTrue();
        verify(addressRepository).deleteByIdAndUserId("a1", "u1");
    }
}
