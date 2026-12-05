
package com.linuxlab.backend.config;

import com.linuxlab.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeAdmin(UserRepository userRepository) {

        return args -> {
            if (userRepository.findByUsername("admin").isPresent()) {
                System.out.println(
                        "Admin account already exists. Password unchanged."
                );
            } else {
                System.out.println(
                        "Admin account not found. No password reset performed."
                );
            }
        };
    }
}
