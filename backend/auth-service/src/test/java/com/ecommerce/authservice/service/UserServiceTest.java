package com.ecommerce.authservice.service;

import com.ecommerce.authservice.dto.UserSummaryResponse;
import com.ecommerce.authservice.model.User;
import com.ecommerce.authservice.repository.UserRepository;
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
class UserServiceTest {

    @Mock UserRepository userRepository;
    @InjectMocks UserService userService;

    private User user(String id, String role) {
        User u = new User();
        u.setId(id);
        u.setUserName("name-" + id);
        u.setEmail(id + "@test.com");
        u.setRole(role);
        return u;
    }

    @Test
    void getAllUsersMapsToSummaryWithoutPasswords() {
        User u = user("u1", "USER");
        u.setPassword("hashed");
        when(userRepository.findAll()).thenReturn(List.of(u));
        List<UserSummaryResponse> result = userService.getAllUsers();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).toString()).doesNotContain("hashed");
    }

    @Test
    void deleteUserRemovesCustomer() {
        when(userRepository.findById("u1")).thenReturn(Optional.of(user("u1", "USER")));
        assertThat(userService.deleteUser("u1")).isTrue();
        verify(userRepository).deleteById("u1");
    }

    @Test
    void deleteUserRefusesToDeleteAdmin() {
        when(userRepository.findById("a1")).thenReturn(Optional.of(user("a1", "ADMIN")));
        assertThat(userService.deleteUser("a1")).isFalse();
        verify(userRepository, never()).deleteById(any());
    }

    @Test
    void deleteUserReturnsFalseWhenMissing() {
        when(userRepository.findById("x")).thenReturn(Optional.empty());
        assertThat(userService.deleteUser("x")).isFalse();
    }
}
