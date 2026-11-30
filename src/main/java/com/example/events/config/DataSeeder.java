package com.example.events.config;

import com.example.events.model.Event;
import com.example.events.model.User;
import com.example.events.repository.EventRepository;
import com.example.events.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

/** Creates demo accounts and events on first run. */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(UserRepository users, EventRepository events, PasswordEncoder encoder) {
        return args -> {
            String configuredAdminPassword = System.getenv("EVENTS_ADMIN_PASSWORD");
            if (users.count() > 0 || events.count() > 0) {
                if (configuredAdminPassword != null && !configuredAdminPassword.isBlank()) {
                    users.findByEmail("admin@events.com").ifPresent(admin -> {
                        admin.setPassword(encoder.encode(configuredAdminPassword));
                        users.save(admin);
                    });
                }
                return;
            }
            String adminPassword = configuredAdminPassword == null || configuredAdminPassword.isBlank()
                    ? "admin123"
                    : configuredAdminPassword;
            users.save(new User("Admin", "admin@events.com", encoder.encode(adminPassword), "ROLE_ADMIN"));
            users.save(new User("Demo User", "user@events.com", encoder.encode("user123"), "ROLE_USER"));
            events.save(new Event("Product Launch Meetup", LocalDate.now().plusDays(7), "Bandra Hub, Mumbai", 50));
            events.save(new Event("Design Systems Workshop", LocalDate.now().plusDays(14), "Online", 2));
        };
    }
}
