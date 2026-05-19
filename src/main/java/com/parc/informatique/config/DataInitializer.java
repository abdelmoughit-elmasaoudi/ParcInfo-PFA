package com.parc.informatique.config;

import com.parc.informatique.model.*;
import com.parc.informatique.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds reference data if the database is empty.
 * Run create_database.sql first to create the schema.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Roles are inserted by create_database.sql; verify they exist
        if (roleRepository.count() == 0) {
            roleRepository.save(Role.builder().name("ADMIN").build());
            roleRepository.save(Role.builder().name("GESTIONNAIRE").build());
            roleRepository.save(Role.builder().name("TECHNICIEN").build());
            roleRepository.save(Role.builder().name("BENEFICIAIRE").build());
            log.info("Default roles created.");
        }

        // Create default admin if no users exist
        if (userRepository.count() == 0) {
            Role adminRole = roleRepository.findByName("ADMIN")
                    .orElseThrow(() -> new RuntimeException("ADMIN role not found"));

            User admin = User.builder()
                    .fullName("Administrateur")
                    .email("admin@parc.local")
                    .password(passwordEncoder.encode("Admin@1234"))
                    .status(true)
                    .role(adminRole)
                    .build();
            userRepository.save(admin);
            log.info("Default admin created → email: admin@parc.local / password: Admin@1234");
        }

        // ── Ensure ALL users use the canonical demo password (Admin@1234) ──
        // Runs on startup. If any password doesn't match Admin@1234, it is reset.
        // This covers: fresh SQL imports, old 'password'-hashed DBs, or any corruption.
        userRepository.findAll().forEach(u -> {
            if (!passwordEncoder.matches("Admin@1234", u.getPassword())) {
                u.setPassword(passwordEncoder.encode("Admin@1234"));
                userRepository.save(u);
                log.info("✅ Password reset for: {} → Admin@1234", u.getEmail());
            }
        });
        log.info("🔐 All passwords verified. Login: admin@parc.local / Admin@1234");
    }
}
