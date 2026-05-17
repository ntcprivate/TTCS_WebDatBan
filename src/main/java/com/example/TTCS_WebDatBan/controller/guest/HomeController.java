package com.example.TTCS_WebDatBan.controller.guest;

import com.example.TTCS_WebDatBan.repository.FoodRepository;
import com.example.TTCS_WebDatBan.repository.RestaurantRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final RestaurantRepository restaurantRepository;
    private final FoodRepository foodRepository;

    public HomeController(RestaurantRepository restaurantRepository, FoodRepository foodRepository) {
        this.restaurantRepository = restaurantRepository;
        this.foodRepository = foodRepository;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(defaultValue = "") String city,
            @RequestParam(defaultValue = "") String cuisineType,
            @RequestParam(defaultValue = "") String serviceType,
            @RequestParam(defaultValue = "") String priceRange,
            Model model
    ) {
        boolean hasSearch = !city.isEmpty()
                || !cuisineType.isEmpty()
                || !serviceType.isEmpty()
                || !priceRange.isEmpty();

        if (hasSearch) {
            model.addAttribute("searchRestaurants",
                    restaurantRepository
                            .findByCityContainingAndCuisineTypeContainingAndServiceTypeContainingAndPriceRangeContainingAndVisibleTrueAndLockedFalse(
                                    city,
                                    cuisineType,
                                    serviceType,
                                    priceRange
                            )
            );
        }

        model.addAttribute("hasSearch", hasSearch);
        model.addAttribute("city", city);
        model.addAttribute("cuisineType", cuisineType);
        model.addAttribute("serviceType", serviceType);
        model.addAttribute("priceRange", priceRange);

        model.addAttribute("featuredRestaurants",
                restaurantRepository.findByFeaturedTrueAndVisibleTrueAndLockedFalse()
        );

        model.addAttribute("homeFoods",
                foodRepository.findByShowOnHomeTrue()
        );

        return "guest/home";
    }
}