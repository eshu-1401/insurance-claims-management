
package com.claims.backend.config;

import com.claims.backend.model.Role;
import com.claims.backend.model.User;
import com.claims.backend.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            createDemoUser(
                    userRepository,
                    passwordEncoder,
                    "Demo Customer",
                    "customer@example.com",
                    "Customer@123",
                    Role.CLAIMANT);

            createDemoUser(
                    userRepository,
                    passwordEncoder,
                    "Demo Claims Officer",
                    "officer@example.com",
                    "Officer@123",
                    Role.CLAIMS_OFFICER);
        };
    }

    private void createDemoUser(
            UserRepository repository,
            PasswordEncoder encoder,
            String name,
            String email,
            String password,
            Role role) {

        User user = repository.findByEmail(email)
                .orElseGet(User::new);

        if (user.getId() == null ||
                "LOGIN_DISABLED".equals(
                        user.getPasswordHash())) {

            user.setName(name);
            user.setEmail(email);
            user.setPasswordHash(
                    encoder.encode(password));
            user.setRole(role);

            repository.save(user);
        }
    }
}
