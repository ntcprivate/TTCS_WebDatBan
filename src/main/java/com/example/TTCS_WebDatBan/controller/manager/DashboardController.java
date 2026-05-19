package com.example.TTCS_WebDatBan.controller.manager;

import com.example.TTCS_WebDatBan.entity.Booking;
import com.example.TTCS_WebDatBan.repository.BookingRepository;
import com.example.TTCS_WebDatBan.repository.FoodRepository;
import com.example.TTCS_WebDatBan.repository.RestaurantRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import com.example.TTCS_WebDatBan.entity.Restaurant;
import com.example.TTCS_WebDatBan.repository.RestaurantRepository;
import com.example.TTCS_WebDatBan.repository.BookingRepository;
import com.example.TTCS_WebDatBan.repository.FoodRepository;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DashboardController {

    private final RestaurantRepository restaurantRepository;
    private final BookingRepository bookingRepository;
    private final FoodRepository foodRepository;

    public DashboardController(RestaurantRepository restaurantRepository,
                               BookingRepository bookingRepository,
                               FoodRepository foodRepository) {
        this.restaurantRepository = restaurantRepository;
        this.bookingRepository = bookingRepository;
        this.foodRepository = foodRepository;
    }

    @GetMapping("/manager/dashboard")
    public String dashboard(Authentication authentication,
                            @RequestParam(required = false) Integer month,
                            @RequestParam(required = false) Integer year,
                            Model model) {
        String phone = authentication.getName();
        LocalDate now = LocalDate.now();

        int selectedMonth = month != null ? month : now.getMonthValue();
        int selectedYear = year != null ? year : now.getYear();

        long monthlyRevenue =
                bookingRepository.getRevenueByManagerPhoneAndMonth(
                        phone,
                        selectedMonth,
                        selectedYear
                );
        List<Restaurant> restaurants =
                restaurantRepository.findByManagerPhoneAndApprovalStatusNot(phone, "REJECTED");

        long totalRestaurants = restaurants.size();
        long totalBookings = bookingRepository.countByManagerPhone(phone);
        long totalVideos = restaurants.stream()
                .filter(r -> r.getVideoUrl() != null && !r.getVideoUrl().isBlank())
                .count();

        model.addAttribute("totalRestaurants", totalRestaurants);
        model.addAttribute("totalBookings", totalBookings);
        model.addAttribute("monthlyRevenue", monthlyRevenue);
        model.addAttribute("totalVideos", totalVideos);
        model.addAttribute("restaurants", restaurants);
        model.addAttribute("monthlyRevenue", monthlyRevenue);
        model.addAttribute("selectedMonth", selectedMonth);
        model.addAttribute("selectedYear", selectedYear);
        return "manager/dashboard";
    }
}