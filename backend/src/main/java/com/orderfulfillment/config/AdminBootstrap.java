package com.orderfulfillment.config;

import com.orderfulfillment.entity.AppUser;
import com.orderfulfillment.enums.Role;
import com.orderfulfillment.repository.AppUserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Outside the dev profile there is no demo data, so the first administrator is created from
 * BOOTSTRAP_ADMIN_PASSWORD when (and only when) the user table is empty.
 */
@Slf4j
@Configuration
@Profile("!dev")
public class AdminBootstrap {

    @Bean
    public CommandLineRunner bootstrapAdmin(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.admin-password:}") String adminPassword) {

        return args -> {
            if (userRepository.count() > 0) {
                return;
            }
            if (adminPassword.isBlank()) {
                log.warn("No users exist and BOOTSTRAP_ADMIN_PASSWORD is not set: nobody will be able to sign in.");
                return;
            }
            userRepository.save(AppUser.builder()
                    .username("admin")
                    .email("admin@localhost")
                    .passwordHash(passwordEncoder.encode(adminPassword))
                    .role(Role.ADMIN)
                    .enabled(true)
                    .build());
            log.info("Created the initial administrator account 'admin'.");
        };
    }
}
