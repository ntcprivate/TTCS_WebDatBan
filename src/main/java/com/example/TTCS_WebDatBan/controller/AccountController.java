package com.example.TTCS_WebDatBan.controller;

import com.example.TTCS_WebDatBan.entity.User;
import com.example.TTCS_WebDatBan.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccountController {

    private final UserRepository userRepository;

    public AccountController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/account")
    public String account(Authentication authentication, Model model) {
        String phone = authentication.getName();

        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

        model.addAttribute("user", user);

        return "account";
    }
}