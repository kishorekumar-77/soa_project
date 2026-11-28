package com.spendwise.auth.config;

import com.spendwise.auth.entity.Role;
import com.spendwise.auth.entity.User;
import com.spendwise.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

@Component
@Profile({"demo", "dev"})
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("kishore")) {
            User demoUser = User.builder()
                    .username("kishore")
                    .email("kishore@example.com")
                    .password(passwordEncoder.encode("Password@123"))
                    .fullName("Kishore Kumar")
                    .role(Role.USER)
                    .build();
            userRepository.save(demoUser);
            log.info("Default demo user created: username='kishore'");
        }

        if (!userRepository.existsByUsername("admin")) {
            User adminUser = User.builder()
                    .username("admin")
                    .email("admin@spendwise.com")
                    .password(passwordEncoder.encode("Admin@123"))
                    .fullName("System Administrator")
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(adminUser);
            log.info("Default admin user created: username='admin'");
        }
    }
}
