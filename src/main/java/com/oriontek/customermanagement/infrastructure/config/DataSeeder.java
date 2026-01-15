package com.oriontek.customermanagement.infrastructure.config;

import com.oriontek.customermanagement.domain.model.Role;
import com.oriontek.customermanagement.domain.model.User;
import com.oriontek.customermanagement.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Data seeder that creates default users on application startup.
 * Creates an admin user if it doesn't exist.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String DEFAULT_ADMIN_EMAIL = "admin@oriontek.do";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    @Override
    public void run(String... args) {
        createDefaultAdminUser();
    }

    private void createDefaultAdminUser() {
        if (userRepository.existsByEmail(DEFAULT_ADMIN_EMAIL)) {
            log.info("Default admin user already exists, skipping creation");
            return;
        }

        User adminUser = User.builder()
                .firstName("Admin")
                .lastName("OrionTek")
                .email(DEFAULT_ADMIN_EMAIL)
                .password(passwordEncoder.encode(DEFAULT_ADMIN_PASSWORD))
                .role(Role.ADMIN)
                .active(true)
                .build();

        userRepository.save(adminUser);
        log.info("Default admin user created successfully: {}", DEFAULT_ADMIN_EMAIL);
        log.info("Default credentials - Email: {} | Password: {}", DEFAULT_ADMIN_EMAIL, DEFAULT_ADMIN_PASSWORD);
    }
}
