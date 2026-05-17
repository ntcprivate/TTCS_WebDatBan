package com.example.TTCS_WebDatBan.config;

import com.example.TTCS_WebDatBan.entity.User;
import com.example.TTCS_WebDatBan.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttribute {

    private final UserRepository userRepository;

    public GlobalModelAttribute(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @ModelAttribute("currentUser")
    public User currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        String phone = authentication.getName();

        return userRepository.findByPhone(phone).orElse(null);
    }
}