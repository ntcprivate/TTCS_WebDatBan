package com.example.TTCS_WebDatBan.controller.admin;

import com.example.TTCS_WebDatBan.entity.Food;
import com.example.TTCS_WebDatBan.repository.FoodRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminFoodHomeController {

    private final FoodRepository foodRepository;

    public AdminFoodHomeController(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    @GetMapping("/admin/tonight-foods")
    public String tonightFoods(Model model) {
        model.addAttribute("foods", foodRepository.findAll());
        return "admin/tonight-foods";
    }

    @PostMapping("/admin/tonight-foods/{id}/toggle")
    public String toggleShowOnHome(@PathVariable Long id) {
        Food food = foodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy món ăn"));

        food.setShowOnHome(food.getShowOnHome() == null || !food.getShowOnHome());

        foodRepository.save(food);

        return "redirect:/admin/tonight-foods";
    }
}