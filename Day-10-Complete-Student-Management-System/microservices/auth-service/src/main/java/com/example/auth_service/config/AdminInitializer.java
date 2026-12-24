
package com.example.auth_service.config;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.auth_service.model.Role;
import com.example.auth_service.model.User;
import com.example.auth_service.repository.UserRepository;

@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.enabled:false}")
    private boolean adminEnabled;

    @Value("${app.admin.name:Administrator}")
    private String adminName;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    public AdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (!adminEnabled) {

            logger.info(
                    "Administrator provisioning is disabled");

            return;
        }

        String email = adminEmail.trim()
                .toLowerCase(Locale.ROOT);

        if (email.isBlank()
                || !email.matches(
                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalStateException(
                    "Valid administrator email is required");
        }

        Optional<User> existingUser =
                userRepository.findByEmailIgnoreCase(email);

        if (existingUser.isPresent()) {

            if (existingUser.get().getRole() != Role.ADMIN) {

                throw new IllegalStateException(
                        "Administrator email belongs to a non-admin account");
            }

            logger.info(
                    "Administrator account already exists");

            return;
        }

        if (adminPassword.isBlank()
                || adminPassword.length() < 12
                || adminPassword.getBytes(
                        StandardCharsets.UTF_8).length > 72) {

            throw new IllegalStateException(
                    "Admin password must contain at least 12 characters "
                    + "and must not exceed 72 bytes");
        }

        User admin = new User();

        admin.setName(adminName.trim());
        admin.setEmail(email);

        admin.setPassword(
                passwordEncoder.encode(adminPassword));

        admin.setRole(Role.ADMIN);
        admin.setStudentId(null);

        userRepository.save(admin);

        logger.info(
                "Administrator account created successfully");
    }
}
