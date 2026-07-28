package com.practice.employee_management.controller;

import com.practice.employee_management.dto.LoginResponse;
import com.practice.employee_management.dto.RegisterRequest;
import com.practice.employee_management.entity.AppUser;
import com.practice.employee_management.service.CustomUserDetailsService;
import com.practice.employee_management.service.JwtService;
import com.practice.employee_management.service.UserAccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserAccountService userAccountService;

    @InjectMocks
    private AuthController controller;

    private RegisterRequest request;

    @BeforeEach
    void setUp() {
        request = new RegisterRequest("NewUser", "secret123");
    }

    @Test
    void register_Success() {
        AppUser createdUser = new AppUser("newuser", "encoded-password", "USER");
        createdUser.setId(1L);
        UserDetails userDetails = User.withUsername("newuser")
                .password("encoded-password")
                .roles("USER")
                .build();

        when(userAccountService.register(any(RegisterRequest.class))).thenReturn(createdUser);
        when(userDetailsService.loadUserByUsername("newuser")).thenReturn(userDetails);
        when(jwtService.generateToken(userDetails)).thenReturn("jwt-token");

        ResponseEntity<LoginResponse> result = controller.register(request);

        assertNotNull(result);
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals("jwt-token", result.getBody().getToken());
        verify(userAccountService).register(any(RegisterRequest.class));
    }
}