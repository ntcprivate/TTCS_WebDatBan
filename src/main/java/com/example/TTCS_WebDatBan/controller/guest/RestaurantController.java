package com.example.TTCS_WebDatBan.controller.guest;

import com.example.TTCS_WebDatBan.entity.Restaurant;
import com.example.TTCS_WebDatBan.repository.FoodRepository;
import com.example.TTCS_WebDatBan.repository.RestaurantRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RestaurantController {

    private final RestaurantRepository restaurantRepository;
    private final FoodRepository foodRepository;

    public RestaurantController(RestaurantRepository restaurantRepository, FoodRepository foodRepository) {
        this.restaurantRepository = restaurantRepository;
        this.foodRepository = foodRepository;
    }

    @GetMapping("/restaurants")
    public String restaurants(
            @RequestParam(defaultValue = "") String city,
            @RequestParam(defaultValue = "") String cuisineType,
            @RequestParam(defaultValue = "") String serviceType,
            @RequestParam(defaultValue = "") String priceRange,
            Model model
    ) {
        model.addAttribute("restaurants",
                restaurantRepository
                        .findByCityContainingAndCuisineTypeContainingAndServiceTypeContainingAndPriceRangeContainingAndVisibleTrueAndLockedFalse(
                                city,
                                cuisineType,
                                serviceType,
                                priceRange
                        )
        );

        model.addAttribute("city", city);
        model.addAttribute("cuisineType", cuisineType);
        model.addAttribute("serviceType", serviceType);
        model.addAttribute("priceRange", priceRange);

        return "guest/restaurants";
    }

    @GetMapping("/restaurants/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        if (!Boolean.TRUE.equals(restaurant.getVisible())
                || Boolean.TRUE.equals(restaurant.getLocked())) {
            return "redirect:/restaurants";
        }

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("foods", foodRepository.findByRestaurantId(id));

        return "guest/restaurant-detail";
    }
}