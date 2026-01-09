package com.example.SpringApp.config;

import com.example.SpringApp.entity.User;
import com.example.SpringApp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initUsers(UserRepository userRepository) {
        return args -> {

            // Prevent duplicate inserts on restart
            if (userRepository.findByEmail("admin@example.com").isPresent()) {
                return;
            }

            User admin = User.builder()
                    .name("Admin User")
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role("ROLE_ADMIN")
                    .build();

            User user = User.builder()
                    .name("Normal User")
                    .email("user@example.com")
                    .password(passwordEncoder.encode("user123"))
                    .role("ROLE_USER")
                    .build();

            userRepository.save(admin);
            userRepository.save(user);

            System.out.println("✅ Default users created");
        };
    }
}
