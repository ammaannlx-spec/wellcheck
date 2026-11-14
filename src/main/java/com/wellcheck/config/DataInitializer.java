package com.wellcheck.config;

import com.wellcheck.model.User;
import com.wellcheck.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(
            UserRepository userRepo,
            PasswordEncoder encoder
    ) {
        return args -> {
            // Only ensure the initial administrator account exists for authorized access
            if (userRepo.count() == 0) {
                User admin = new User();
                admin.setEmail("coordinator@wellcheck.gov");
                admin.setFullName("Disaster Coordinator HQ");
                admin.setMobile("9876543210");
                admin.setPassword(encoder.encode("Emergency#2026"));
                admin.setRole("DISASTER_COORDINATOR");
                admin.setLocality("HQ Command Room");
                userRepo.save(admin);
            }
            // All other incident, alert, relief, road, team, and audit records start completely empty
            // and are populated strictly through live citizen submissions, admin actions, and connected APIs.
        };
    }
}
