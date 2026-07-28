package com.practice.employee_management.service;

import com.practice.employee_management.dto.RegisterRequest;
import com.practice.employee_management.entity.AppUser;
import com.practice.employee_management.exception.DuplicateUserException;
import com.practice.employee_management.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserAccountServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserAccountService userAccountService;

    private RegisterRequest request;

    @BeforeEach
    void setUp() {
        request = new RegisterRequest("NewUser", "secret123");
    }

    @Test
    void register_Success() {
        when(userRepository.existsByUsernameIgnoreCase("newuser")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-password");

        AppUser savedUser = new AppUser("newuser", "encoded-password", "USER");
        savedUser.setId(1L);
        when(userRepository.save(any(AppUser.class))).thenReturn(savedUser);

        AppUser result = userAccountService.register(request);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("newuser", result.getUsername());
        assertEquals("USER", result.getRole());
        verify(userRepository).save(any(AppUser.class));
    }

    @Test
    void register_DuplicateUsername_ThrowsException() {
        when(userRepository.existsByUsernameIgnoreCase("newuser")).thenReturn(true);

        assertThrows(DuplicateUserException.class, () -> userAccountService.register(request));

        verify(userRepository, never()).save(any(AppUser.class));
    }
}