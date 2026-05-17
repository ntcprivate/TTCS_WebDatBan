package com.example.TTCS_WebDatBan.config;

import com.example.TTCS_WebDatBan.entity.User;
import com.example.TTCS_WebDatBan.enums.RoleName;
import com.example.TTCS_WebDatBan.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (userRepository.findByPhone("0999999999").isEmpty()) {

            User admin = new User();

            admin.setFullName("System Admin");
            admin.setPhone("0999999999");
            admin.setEmail("ntcmailprivate@gmail.com");
            admin.setPassword(passwordEncoder.encode("admin"));
            admin.setRole(RoleName.ADMIN);
            admin.setEnabled(true);
            admin.setLocked(false);

            userRepository.save(admin);

            System.out.println("Đã tạo tài khoản admin hệ thống");
        }
    }
}