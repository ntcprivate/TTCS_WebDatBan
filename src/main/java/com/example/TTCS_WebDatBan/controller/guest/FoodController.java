package com.example.TTCS_WebDatBan.controller.guest;

import com.example.TTCS_WebDatBan.entity.Food;
import com.example.TTCS_WebDatBan.repository.FoodRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class FoodController {

    private final FoodRepository foodRepository;

    public FoodController(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    @GetMapping("/foods")
    public String foods(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "") String priceRange,
            Model model
    ) {
        List<Food> foods;

        if (!keyword.isEmpty()) {

            foods = foodRepository
                    .findByNameContainingAndRestaurantApprovalStatusAndRestaurantVisibleTrueAndRestaurantLockedFalse(
                            keyword,
                            "APPROVED"
                    );

        } else {

            foods = foodRepository
                    .findByRestaurantApprovalStatusAndRestaurantVisibleTrueAndRestaurantLockedFalse(
                            "APPROVED"
                    );
        }

        if (!priceRange.isEmpty()) {
            foods = foods.stream()
                    .filter(food -> matchPriceRange(food.getPrice(), priceRange))
                    .collect(Collectors.toList());
        }

        model.addAttribute("foods", foods);
        model.addAttribute("keyword", keyword);
        model.addAttribute("priceRange", priceRange);

        return "guest/foods";
    }

    private boolean matchPriceRange(Integer price, String priceRange) {
        if (price == null) {
            return false;
        }

        return switch (priceRange) {
            case "under_50000" -> price <= 50000;
            case "50000_200000" -> price >= 50000 && price <= 200000;
            case "200000_500000" -> price >= 200000 && price <= 500000;
            case "over_500000" -> price >= 500000;
            default -> true;
        };
    }
}