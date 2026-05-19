package com.example.TTCS_WebDatBan.controller.admin;

import com.example.TTCS_WebDatBan.enums.RoleName;
import com.example.TTCS_WebDatBan.repository.BookingRepository;
import com.example.TTCS_WebDatBan.repository.RestaurantRepository;
import com.example.TTCS_WebDatBan.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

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
    public String dashboard(Model model,
                            @RequestParam(required = false) Integer month,
                            @RequestParam(required = false) Integer year) {

        long totalUsers = userRepository.count();
        long totalManagers = userRepository.countByRole(RoleName.MANAGER);
        long totalCustomers = userRepository.countByRole(RoleName.CUSTOMER);

        long totalRestaurants =
                restaurantRepository.countByApprovalStatus("APPROVED");

        long totalBookings = bookingRepository.count();

        LocalDate now = LocalDate.now();

        int selectedMonth =
                month != null ? month : now.getMonthValue();

        int selectedYear =
                year != null ? year : now.getYear();

        long monthlyRevenue =
                bookingRepository.getRevenueByMonth(
                        selectedMonth,
                        selectedYear
                );

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalManagers", totalManagers);
        model.addAttribute("totalCustomers", totalCustomers);
        model.addAttribute("totalRestaurants", totalRestaurants);
        model.addAttribute("totalBookings", totalBookings);

        model.addAttribute("monthlyRevenue", monthlyRevenue);
        model.addAttribute("selectedMonth", selectedMonth);
        model.addAttribute("selectedYear", selectedYear);

        return "admin/dashboard";
    }
}