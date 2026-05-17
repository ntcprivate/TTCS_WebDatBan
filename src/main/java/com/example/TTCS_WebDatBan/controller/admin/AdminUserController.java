package com.example.TTCS_WebDatBan.controller.admin;

import com.example.TTCS_WebDatBan.entity.User;
import com.example.TTCS_WebDatBan.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminUserController {

    private final UserRepository userRepository;

    public AdminUserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/admin/users")
    public String users(Model model, Authentication authentication) {
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("currentPhone", authentication.getName());
        return "admin/users";
    }

    @PostMapping("/admin/users/{id}/toggle-lock")
    public String toggleLock(@PathVariable Long id,
                             Authentication authentication) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

        String currentPhone = authentication.getName();

        if (user.getPhone().equals(currentPhone)) {
            return "redirect:/admin/users";
        }

        user.setLocked(!user.isLocked());
        userRepository.save(user);

        return "redirect:/admin/users";
    }
}