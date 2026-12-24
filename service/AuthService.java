package com.pos.service;

import com.pos.config.JwtUtil;
import com.pos.domain.UserRole;
import com.pos.dto.AuthResponse;
import com.pos.dto.LoginRequest;
import com.pos.model.User;
import com.pos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse signup(User user) {
        if (userRepository.findByEmail(user.getEmail()) != null) {
            throw new RuntimeException("Email is already registered");
        }
        if (user.getRole() != UserRole.ROLE_STORE_ADMIN) {
            throw new RuntimeException("You can only sign up as a store owner");
        }

        user.setId(null);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setLastLogin(LocalDateTime.now());
        User saved = userRepository.save(user);

        String token = jwtUtil.createToken(saved.getEmail(), saved.getRole().name());
        return new AuthResponse(token, "Registered successfully", saved);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email());
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new RuntimeException("Wrong email or password");
        }

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtUtil.createToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, "Login successful", user);
    }
}
