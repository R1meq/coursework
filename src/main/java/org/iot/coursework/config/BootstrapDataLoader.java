package org.iot.coursework.config;

import lombok.RequiredArgsConstructor;
import org.iot.coursework.entity.Administrator;
import org.iot.coursework.entity.enums.UserRole;
import org.iot.coursework.repository.AdministratorRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Bootstrap loader to create first administrator on application startup
 * This runs only once when no administrators exist in the database
 */
@Component
@RequiredArgsConstructor
public class BootstrapDataLoader implements ApplicationRunner {

    private final AdministratorRepository administratorRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Create first admin if no admins exist
        if (administratorRepository.count() == 0) {
            Administrator admin = new Administrator();
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setMiddleName("System");
            admin.setEmail("admin@hospital.com");
            admin.setPhoneNumber("+1234567890");
            admin.setPassword(passwordEncoder.encode("Admin123!"));
            admin.setRole(UserRole.ADMINISTRATOR);
            admin.setAccessLevel(1);

            administratorRepository.save(admin);

            System.out.println("=======================================================");
            System.out.println("BOOTSTRAP: First Administrator Created!");
            System.out.println("   Email:    admin@hospital.com");
            System.out.println("   Password: Admin123!");
            System.out.println("   ");
            System.out.println("   Use these credentials to login and create doctors.");
            System.out.println("=======================================================");
        }
    }
}

