package com.pos.config;

import com.pos.domain.UserRole;
import com.pos.model.User;
import com.pos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("admin@pos.com") != null) {
            return;
        }
        User admin = new User();
        admin.setFullName("Super Admin");
        admin.setEmail("admin@pos.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(UserRole.ROLE_ADMIN);
        admin.setCreatedAt(LocalDateTime.now());
        userRepository.save(admin);
    }
}
