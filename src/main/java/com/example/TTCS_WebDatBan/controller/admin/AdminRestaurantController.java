package com.example.TTCS_WebDatBan.controller.admin;

import com.example.TTCS_WebDatBan.entity.Restaurant;
import com.example.TTCS_WebDatBan.repository.RestaurantRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminRestaurantController {

    private final RestaurantRepository restaurantRepository;

    public AdminRestaurantController(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    @GetMapping("/admin/restaurants")
    public String restaurants(Model model) {
        model.addAttribute(
                "restaurants",
                restaurantRepository.findByApprovalStatusOrderByIdDesc("APPROVED")
        );

        return "admin/restaurants";
    }
    @PostMapping("/admin/restaurants/{id}/toggle-visible")
    public String toggleVisible(@PathVariable Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        restaurant.setVisible(restaurant.getVisible() == null || !restaurant.getVisible());
        restaurantRepository.save(restaurant);

        return "redirect:/admin/restaurants";
    }

    @PostMapping("/admin/restaurants/{id}/toggle-locked")
    public String toggleLocked(@PathVariable Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        restaurant.setLocked(restaurant.getLocked() == null || !restaurant.getLocked());
        restaurantRepository.save(restaurant);

        return "redirect:/admin/restaurants";
    }
    @PostMapping("/admin/restaurants/{id}/toggle-featured")
    public String toggleFeatured(@PathVariable Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        restaurant.setFeatured(restaurant.getFeatured() == null || !restaurant.getFeatured());
        restaurantRepository.save(restaurant);

        return "redirect:/admin/restaurants";
    }
}