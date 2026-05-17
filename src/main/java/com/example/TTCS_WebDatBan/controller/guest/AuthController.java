package com.example.TTCS_WebDatBan.controller.guest;

import com.example.TTCS_WebDatBan.enums.RoleName;
import com.example.TTCS_WebDatBan.entity.User;
import com.example.TTCS_WebDatBan.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String register() {
        return "auth/register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String fullName,
                             @RequestParam String phone,
                             @RequestParam(required = false) String email,
                             @RequestParam String password,
                             @RequestParam String confirmPassword,
                             RedirectAttributes redirectAttributes) {

        try {
            validateRegister(fullName, phone, email, password, confirmPassword);

            User user = new User();
            user.setFullName(fullName.trim());
            user.setPhone(phone.trim());
            user.setEmail(StringUtils.hasText(email) ? email.trim() : null);
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(RoleName.CUSTOMER);
            user.setEnabled(true);
            user.setLocked(false);

            userRepository.save(user);

            redirectAttributes.addFlashAttribute("success", "Đăng ký thành công. Vui lòng đăng nhập.");
            return "redirect:/login";

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            redirectAttributes.addFlashAttribute("fullName", fullName);
            redirectAttributes.addFlashAttribute("phone", phone);
            redirectAttributes.addFlashAttribute("email", email);

            return "redirect:/register";
        }
    }

    private void validateRegister(String fullName,
                                  String phone,
                                  String email,
                                  String password,
                                  String confirmPassword) {

        if (!StringUtils.hasText(fullName)) {
            throw new IllegalArgumentException("Vui lòng nhập họ và tên");
        }

        if (!StringUtils.hasText(phone)) {
            throw new IllegalArgumentException("Vui lòng nhập số điện thoại");
        }

        if (!phone.matches("^0\\d{9}$")) {
            throw new IllegalArgumentException("Số điện thoại phải có 10 số và bắt đầu bằng số 0");
        }

        if (userRepository.existsByPhone(phone)) {
            throw new IllegalArgumentException("Số điện thoại đã được đăng ký");
        }

        if (StringUtils.hasText(email) && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email đã được đăng ký");
        }

        if (!StringUtils.hasText(password)) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu");
        }

        if (password.length() < 3) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 3 ký tự");
        }

        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Mật khẩu nhập lại không khớp");
        }
    }
}