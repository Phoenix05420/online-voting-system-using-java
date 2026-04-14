package com.ovs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.CommandLineRunner;
import com.ovs.repository.AdminRepository;
import com.ovs.model.Admin;

@SpringBootApplication
public class WebVoteHubApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(WebVoteHubApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(WebVoteHubApplication.class, args);
    }

    @Bean
    public CommandLineRunner initDatabase(AdminRepository adminRepository, org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        return args -> {
            boolean adminExists = false;
            for (Admin admin : adminRepository.findAll()) {
                if ("admin".equals(admin.getUsername())) {
                    adminExists = true;
                    if ("admin123".equals(admin.getPasswordHash())) {
                        admin.setPasswordHash(passwordEncoder.encode("admin123"));
                        adminRepository.save(admin);
                        System.out.println("Auto-patched existing plain-text admin password to BCrypt hash.");
                    } else if (admin.getPasswordHash().equals("$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07OfGr7ODzByq89336")) {
                        // Patch the bad hash left by the previous versions
                        admin.setPasswordHash(passwordEncoder.encode("admin123"));
                        adminRepository.save(admin);
                        System.out.println("Auto-patched existing bad BCrypt admin password to a valid BCrypt hash.");
                    }
                    break;
                }
            }
            if (!adminExists) {
                Admin defaultAdmin = new Admin();
                defaultAdmin.setUsername("admin");
                defaultAdmin.setPasswordHash(passwordEncoder.encode("admin123"));
                adminRepository.save(defaultAdmin);
                System.out.println("Default admin user created successfully.");
            }
        };
    }
}
