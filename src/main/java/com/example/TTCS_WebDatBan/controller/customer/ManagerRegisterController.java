package com.example.TTCS_WebDatBan.controller.customer;

import com.example.TTCS_WebDatBan.entity.ManagerRequest;
import com.example.TTCS_WebDatBan.entity.User;
import com.example.TTCS_WebDatBan.repository.ManagerRequestRepository;
import com.example.TTCS_WebDatBan.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.TTCS_WebDatBan.service.EmailService;

import java.time.LocalDateTime;

@Controller
public class ManagerRegisterController {

    private final UserRepository userRepository;
    private final ManagerRequestRepository managerRequestRepository;
    private final EmailService emailService;

    public ManagerRegisterController(UserRepository userRepository,
                                     ManagerRequestRepository managerRequestRepository,
                                     EmailService emailService) {
        this.userRepository = userRepository;
        this.managerRequestRepository = managerRequestRepository;
        this.emailService = emailService;
    }

    @GetMapping("/customer/register-manager")
    public String registerManager(Authentication authentication, Model model) {
        String phone = authentication.getName();

        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        model.addAttribute("user", user);
        model.addAttribute("request",
                managerRequestRepository.findTopByPhoneOrderByCreatedAtDesc(phone).orElse(null));

        return "customer/register-manager";
    }

    @PostMapping("/customer/register-manager")
    public String submitRegisterManager(Authentication authentication,
                                        @RequestParam String citizenId,
                                        @RequestParam String email,
                                        @RequestParam String reason) {
        String phone = authentication.getName();

        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        ManagerRequest request = new ManagerRequest();
        request.setFullName(user.getFullName());
        request.setPhone(user.getPhone());
        request.setCitizenId(citizenId);
        request.setEmail(email);
        request.setReason(reason);
        request.setStatus("PENDING");
        request.setCreatedAt(LocalDateTime.now());

        user.setEmail(email);

        managerRequestRepository.save(request);
        userRepository.save(user);
        emailService.sendManagerRequestToAdmin(request);

        return "redirect:/customer/register-manager";
    }

}