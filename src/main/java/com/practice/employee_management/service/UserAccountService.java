package com.practice.employee_management.service;

import com.practice.employee_management.dto.RegisterRequest;
import com.practice.employee_management.entity.AppUser;
import com.practice.employee_management.exception.DuplicateUserException;
import com.practice.employee_management.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AppUser register(RegisterRequest request) {
        return createUser(request.getUsername(), request.getPassword(), "USER");
    }

    @Transactional
    public AppUser createUser(String username, String rawPassword, String role) {
        String normalizedUsername = username.trim().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
            throw new DuplicateUserException("User with username " + normalizedUsername + " already exists");
        }

        AppUser user = new AppUser();
        user.setUsername(normalizedUsername);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role.toUpperCase());

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public long countUsers() {
        return userRepository.count();
    }
}