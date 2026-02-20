package com.ravi.mobileshop.config;

import com.ravi.mobileshop.entity.AppUser;
import com.ravi.mobileshop.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(AppUserRepository repo, PasswordEncoder encoder) {
        return args -> {

            if (repo.findByUsername("admin").isEmpty()) {

                AppUser admin = new AppUser();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRole("ADMIN");

                repo.save(admin);

                System.out.println("🔥 ADMIN CREATED WITH PASSWORD: admin123 🔥");
            }
        };
    }
}
