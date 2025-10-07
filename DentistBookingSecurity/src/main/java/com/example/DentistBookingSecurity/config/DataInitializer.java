package com.example.DentistBookingSecurity.config;


import com.example.DentistBookingSecurity.entity.Role;
import com.example.DentistBookingSecurity.entity.User;
import com.example.DentistBookingSecurity.repository.RoleRepository;
import com.example.DentistBookingSecurity.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner init(RoleRepository roleRepo, UserRepository userRepo, PasswordEncoder encoder) {
        return args -> {
            roleRepo.findByName("ROLE_ADMIN").orElseGet(() -> roleRepo.save(new Role("ROLE_ADMIN")));
            roleRepo.findByName("ROLE_USER").orElseGet(() -> roleRepo.save(new Role("ROLE_USER")));

            if (userRepo.findByEmail("admin@local").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("admin@local");
                admin.setPassword(encoder.encode("admin123"));
                admin.getRoles().add(roleRepo.findByName("ROLE_ADMIN").get());
                userRepo.save(admin);
            }
        };
    }
}

