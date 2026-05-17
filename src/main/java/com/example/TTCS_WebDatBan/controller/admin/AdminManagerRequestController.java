package com.example.TTCS_WebDatBan.controller.admin;

import com.example.TTCS_WebDatBan.entity.ManagerRequest;
import com.example.TTCS_WebDatBan.entity.User;
import com.example.TTCS_WebDatBan.enums.RoleName;
import com.example.TTCS_WebDatBan.repository.ManagerRequestRepository;
import com.example.TTCS_WebDatBan.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.TTCS_WebDatBan.service.EmailService;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminManagerRequestController {

    private final ManagerRequestRepository managerRequestRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public AdminManagerRequestController(ManagerRequestRepository managerRequestRepository,
                                         UserRepository userRepository,
                                         EmailService emailService) {
        this.managerRequestRepository = managerRequestRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    @GetMapping("/admin/manager-requests")
    public String managerRequests(Model model) {
        model.addAttribute("requests", managerRequestRepository.findAll());
        return "admin/manager-requests";
    }

    @PostMapping("/admin/manager-requests/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        ManagerRequest request = managerRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu"));

        if (!"PENDING".equals(request.getStatus())) {
            redirectAttributes.addFlashAttribute("error",
                    "Yêu cầu này đã được xử lý trước đó.");
            return "redirect:/admin/manager-requests";
        }

        User user = userRepository.findByPhone(request.getPhone())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        request.setStatus("APPROVED");
        user.setRole(RoleName.MANAGER);

        managerRequestRepository.save(request);
        userRepository.save(user);

        emailService.sendManagerApprovedEmail(request);

        redirectAttributes.addFlashAttribute("success",
                "Đã duyệt yêu cầu Manager thành công.");

        return "redirect:/admin/manager-requests";
    }

    @PostMapping("/admin/manager-requests/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        ManagerRequest request = managerRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu"));

        if (!"PENDING".equals(request.getStatus())) {
            redirectAttributes.addFlashAttribute("error",
                    "Yêu cầu này đã được xử lý trước đó.");
            return "redirect:/admin/manager-requests";
        }

        request.setStatus("REJECTED");
        managerRequestRepository.save(request);

        emailService.sendManagerRejectedEmail(request);

        redirectAttributes.addFlashAttribute("success",
                "Đã từ chối yêu cầu Manager.");

        return "redirect:/admin/manager-requests";
    }
    @GetMapping("/admin/manager-requests/{id}/approve")
    public String approveFromEmail(@PathVariable Long id,
                                   RedirectAttributes redirectAttributes) {
        return approve(id, redirectAttributes);
    }

    @GetMapping("/admin/manager-requests/{id}/reject")
    public String rejectFromEmail(@PathVariable Long id,
                                  RedirectAttributes redirectAttributes) {
        return reject(id, redirectAttributes);
    }
}