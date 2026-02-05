package com.example.assignment.service;

import com.example.assignment.dto.AuthRequest;
import com.example.assignment.dto.AuthResponse;
import com.example.assignment.dto.RegisterRequest;
import com.example.assignment.entity.Role;
import com.example.assignment.entity.User;
import com.example.assignment.repository.UserRepository;
import com.example.assignment.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * AuthenticationService: Handles user registration and login.
 */
@Service
@RequiredArgsConstructor
public class AuthenticationService {

        private final UserRepository repository; // To save/find users in DB
        private final PasswordEncoder passwordEncoder; // To hash passwords (security)
        private final JwtUtils jwtService; // To generate JWT tokens
        private final AuthenticationManager authenticationManager; // Spring Security's auth manager

        // Handle User Registration
        public AuthResponse register(RegisterRequest request) {
                var user = User.builder()
                                .name(request.getName())
                                .email(request.getEmail())
                                .password(passwordEncoder.encode(request.getPassword())) // Encrypt password before
                                                                                         // saving
                                .role(request.getRole() != null ? request.getRole() : Role.USER) // Default role is USER
                                .build();
                repository.save(user); // Save to MongoDB
                var jwtToken = jwtService.generateToken(user); // Create a token for them
                return AuthResponse.builder()
                                .token(jwtToken)
                                .build();
        }

        // Handle User Login
        public AuthResponse authenticate(AuthRequest request) {
                // This will check if username/password are correct. Throws exception if not.
                authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                                request.getEmail(),
                                                request.getPassword()));

                // If we get here, the user is authenticated. Let's find them.
                var user = repository.findByEmail(request.getEmail())
                                .orElseThrow();

                // Generate a new token for the user
                var jwtToken = jwtService.generateToken(user);
                return AuthResponse.builder()
                                .token(jwtToken)
                                .build();
        }
}
