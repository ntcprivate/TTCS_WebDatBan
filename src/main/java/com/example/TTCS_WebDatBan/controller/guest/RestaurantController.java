package com.example.TTCS_WebDatBan.controller.guest;

import com.example.TTCS_WebDatBan.entity.Restaurant;
import com.example.TTCS_WebDatBan.repository.BookingRepository;
import com.example.TTCS_WebDatBan.repository.FoodRepository;
import com.example.TTCS_WebDatBan.repository.RestaurantCommentRepository;
import com.example.TTCS_WebDatBan.repository.RestaurantRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class RestaurantController {

    private final RestaurantRepository restaurantRepository;
    private final FoodRepository foodRepository;
    private final RestaurantCommentRepository restaurantCommentRepository;
    private final BookingRepository bookingRepository;

    public RestaurantController(RestaurantRepository restaurantRepository,
                                FoodRepository foodRepository,
                                RestaurantCommentRepository restaurantCommentRepository,
                                BookingRepository bookingRepository) {
        this.restaurantRepository = restaurantRepository;
        this.foodRepository = foodRepository;
        this.restaurantCommentRepository = restaurantCommentRepository;
        this.bookingRepository = bookingRepository;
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
    public String detail(@PathVariable Long id,
                         Authentication authentication,
                         Model model) {

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        if (!Boolean.TRUE.equals(restaurant.getVisible())
                || Boolean.TRUE.equals(restaurant.getLocked())) {
            return "redirect:/restaurants";
        }

        boolean canComment = false;

        if (authentication != null) {

            String phone = authentication.getName();

            boolean hasCompletedBooking =
                    bookingRepository.existsByRestaurantIdAndCustomerPhoneAndStatusIn(
                            id,
                            phone,
                            List.of("Đã hoàn thành")
                    );

            boolean isRestaurantOwner =
                    phone.equals(restaurant.getManagerPhone());

            boolean isAdmin =
                    authentication.getAuthorities()
                            .stream()
                            .anyMatch(auth ->
                                    auth.getAuthority().equals("ROLE_ADMIN")
                            );

            canComment =
                    hasCompletedBooking
                            || isRestaurantOwner
                            || isAdmin;
        }

        var comments = restaurantCommentRepository
                .findByRestaurantIdAndParentIsNullOrderByCreatedAtDesc(id);

        int commentCount = comments.size();

        for (var comment : comments) {
            if (comment.getReplies() != null) {
                commentCount += comment.getReplies().size();
            }
        }

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("foods", foodRepository.findByRestaurantId(id));

        model.addAttribute("comments", comments);
        model.addAttribute("commentCount", commentCount);

        model.addAttribute("canComment", canComment);
        Double averageRating =
                restaurantCommentRepository.getAverageRatingByRestaurantId(id);

        long totalRatings =
                restaurantCommentRepository.countRatingByRestaurantId(id);

        model.addAttribute("averageRating", averageRating);
        model.addAttribute("totalRatings", totalRatings);
        return "guest/restaurant-detail";
    }
}