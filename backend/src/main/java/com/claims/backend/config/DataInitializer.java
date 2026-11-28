
package com.claims.backend.config;

import com.claims.backend.model.Role;
import com.claims.backend.model.User;
import com.claims.backend.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeUsers(
            UserRepository userRepository) {

        return args -> {

            if (userRepository.findByEmail(
                    "customer@example.com").isEmpty()) {

                User customer = new User();
                customer.setName("Demo Customer");
                customer.setEmail("customer@example.com");
                customer.setPasswordHash("LOGIN_DISABLED");
                customer.setRole(Role.CLAIMANT);

                userRepository.save(customer);
            }

            if (userRepository.findByEmail(
                    "officer@example.com").isEmpty()) {

                User officer = new User();
                officer.setName("Demo Claims Officer");
                officer.setEmail("officer@example.com");
                officer.setPasswordHash("LOGIN_DISABLED");
                officer.setRole(Role.CLAIMS_OFFICER);

                userRepository.save(officer);
            }
        };
    }
}
