package com.example.TTCS_WebDatBan.controller.admin;

import com.example.TTCS_WebDatBan.enums.RoleName;
import com.example.TTCS_WebDatBan.repository.BookingRepository;
import com.example.TTCS_WebDatBan.repository.RestaurantRepository;
import com.example.TTCS_WebDatBan.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminDashboardController {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final BookingRepository bookingRepository;

    public AdminDashboardController(UserRepository userRepository,
                                    RestaurantRepository restaurantRepository,
                                    BookingRepository bookingRepository) {
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.bookingRepository = bookingRepository;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {

        long totalUsers = userRepository.count();
        long totalManagers = userRepository.countByRole(RoleName.MANAGER);
        long totalCustomers = userRepository.countByRole(RoleName.CUSTOMER);
        long totalRestaurants =
                restaurantRepository.countByApprovalStatus("APPROVED");
        long totalBookings = bookingRepository.count();

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalManagers", totalManagers);
        model.addAttribute("totalCustomers", totalCustomers);
        model.addAttribute("totalRestaurants", totalRestaurants);
        model.addAttribute("totalBookings", totalBookings);

        return "admin/dashboard";
    }
}