package com.practice.employee_management.controller;

import com.practice.employee_management.dto.RegisterRequest;
import com.practice.employee_management.dto.LoginRequest;
import com.practice.employee_management.dto.LoginResponse;
import com.practice.employee_management.service.UserAccountService;
import com.practice.employee_management.service.CustomUserDetailsService;
import com.practice.employee_management.service.JwtService;
import jakarta.validation.Valid;
import com.practice.employee_management.entity.AppUser;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UserAccountService userAccountService;

    public AuthController(AuthenticationManager authenticationManager,
                          CustomUserDetailsService userDetailsService,
                          JwtService jwtService,
                          UserAccountService userAccountService) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.userAccountService = userAccountService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        final UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        final String jwt = jwtService.generateToken(userDetails);

        return ResponseEntity.ok(new LoginResponse(jwt));
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        AppUser createdUser = userAccountService.register(request);
        UserDetails userDetails = userDetailsService.loadUserByUsername(createdUser.getUsername());
        String jwt = jwtService.generateToken(userDetails);

        return ResponseEntity.status(201).body(new LoginResponse(jwt));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            String username = jwtService.extractUsername(token);
            if (username != null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                String newToken = jwtService.generateToken(userDetails);
                return ResponseEntity.ok(new LoginResponse(newToken));
            }
        }
        return ResponseEntity.badRequest().build();
    }
}
