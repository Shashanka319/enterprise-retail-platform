package com.retail.authservice.service;

import com.retail.authservice.dto.AuthResponse;
import com.retail.authservice.dto.LoginRequest;
import com.retail.authservice.dto.RegisterRequest;
import com.retail.authservice.entity.Role;
import com.retail.authservice.entity.User;
import com.retail.authservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        String cleanUsername = request.getUsername().trim();
        String cleanEmail = request.getEmail().trim();

        if (userRepository.findByUsernameIgnoreCase(cleanUsername).isPresent()) {
            throw new RuntimeException("Username is already taken");
        }
        if (userRepository.findByEmailIgnoreCase(cleanEmail).isPresent()) {
            throw new RuntimeException("Email is already registered");
        }

        Role assignedRole = (request.getRole() != null) ? request.getRole() : Role.ROLE_CUSTOMER;

        User user = new User(
                cleanUsername,
                cleanEmail,
                passwordEncoder.encode(request.getPassword()),
                assignedRole
        );

        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser);

        return new AuthResponse(token, savedUser.getUsername(), savedUser.getRole().name(), "User registered successfully");
    }

    public AuthResponse login(LoginRequest request) {
        String cleanUsername = request.getUsername().trim();

        User user = userRepository.findByUsernameIgnoreCase(cleanUsername)
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid username or password");
        }

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, user.getUsername(), user.getRole().name(), "Login successful");
    }
}