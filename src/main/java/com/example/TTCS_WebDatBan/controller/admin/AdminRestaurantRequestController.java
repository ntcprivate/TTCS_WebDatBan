package com.example.TTCS_WebDatBan.controller.admin;

import com.example.TTCS_WebDatBan.entity.Restaurant;
import com.example.TTCS_WebDatBan.repository.RestaurantRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.TTCS_WebDatBan.service.EmailService;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminRestaurantRequestController {

    private final RestaurantRepository restaurantRepository;
    private final EmailService emailService;
    public AdminRestaurantRequestController(RestaurantRepository restaurantRepository,
                                            EmailService emailService) {
        this.restaurantRepository = restaurantRepository;
        this.emailService = emailService;
    }

    @GetMapping("/admin/restaurant-requests")
    public String restaurantRequests(Model model) {

        model.addAttribute(
                "restaurants",
                restaurantRepository.findAll()
        );

        return "admin/restaurant-requests";
    }
    @PostMapping("/admin/restaurant-requests/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        if (!"PENDING".equals(restaurant.getApprovalStatus())) {
            redirectAttributes.addFlashAttribute("error", "Nhà hàng này đã được xử lý trước đó.");
            return "redirect:/admin/restaurant-requests";
        }

        restaurant.setApprovalStatus("APPROVED");
        restaurant.setVisible(true);
        restaurant.setLocked(false);

        restaurantRepository.save(restaurant);

        emailService.sendRestaurantApprovedEmail(restaurant);

        redirectAttributes.addFlashAttribute("success", "Đã duyệt nhà hàng thành công.");

        return "redirect:/admin/restaurant-requests";
    }

    @PostMapping("/admin/restaurant-requests/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        if (!"PENDING".equals(restaurant.getApprovalStatus())) {
            redirectAttributes.addFlashAttribute("error", "Nhà hàng này đã được xử lý trước đó.");
            return "redirect:/admin/restaurant-requests";
        }

        restaurant.setApprovalStatus("REJECTED");
        restaurant.setVisible(false);
        restaurant.setLocked(true);

        restaurantRepository.save(restaurant);

        emailService.sendRestaurantRejectedEmail(restaurant);

        redirectAttributes.addFlashAttribute("success", "Đã từ chối nhà hàng.");

        return "redirect:/admin/restaurant-requests";
    }

    @GetMapping("/admin/restaurant-requests/{id}/approve")
    public String approveFromEmail(@PathVariable Long id,
                                   RedirectAttributes redirectAttributes) {
        return approve(id, redirectAttributes);
    }

    @GetMapping("/admin/restaurant-requests/{id}/reject")
    public String rejectFromEmail(@PathVariable Long id,
                                  RedirectAttributes redirectAttributes) {
        return reject(id, redirectAttributes);
    }
}