package com.example.TTCS_WebDatBan.controller.guest;

import com.example.TTCS_WebDatBan.entity.Booking;
import com.example.TTCS_WebDatBan.entity.Restaurant;
import com.example.TTCS_WebDatBan.repository.BookingRepository;
import com.example.TTCS_WebDatBan.repository.FoodRepository;
import com.example.TTCS_WebDatBan.repository.RestaurantRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import com.example.TTCS_WebDatBan.entity.Food;
import com.example.TTCS_WebDatBan.entity.BookingItem;

import java.util.ArrayList;
import java.util.List;
import com.example.TTCS_WebDatBan.service.EmailService;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
public class BookingController {

    private final RestaurantRepository restaurantRepository;
    private final FoodRepository foodRepository;
    private final BookingRepository bookingRepository;
    private final EmailService emailService;

    public BookingController(RestaurantRepository restaurantRepository,
                             FoodRepository foodRepository,
                             BookingRepository bookingRepository,
                             EmailService emailService) {
        this.restaurantRepository = restaurantRepository;
        this.foodRepository = foodRepository;
        this.bookingRepository = bookingRepository;
        this.emailService = emailService;
    }

    @GetMapping("/restaurants/{restaurantId}/booking")
    public String booking(@PathVariable Long restaurantId,
                          Model model,
                          @ModelAttribute("currentUser") com.example.TTCS_WebDatBan.entity.User currentUser) {

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("foods", foodRepository.findByRestaurantId(restaurantId));
        model.addAttribute("currentUser", currentUser);

        return "guest/booking";
    }
    @PostMapping("/restaurants/{restaurantId}/booking")
    public String createBooking(@PathVariable Long restaurantId,
                                Booking booking,
                                @RequestParam(required = false) List<Long> foodIds,
                                @RequestParam(required = false) List<Integer> quantities,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        if (booking.getBookingDate().isBefore(today)) {
            redirectAttributes.addFlashAttribute("error", "Không thể đặt ngày trong quá khứ");
            return "redirect:/restaurants/" + restaurantId + "/booking";
        }

        if (booking.getBookingDate().isEqual(today)
                && booking.getBookingTime().isBefore(now)) {
            redirectAttributes.addFlashAttribute("error", "Không thể đặt giờ đã qua");
            return "redirect:/restaurants/" + restaurantId + "/booking";
        }

        booking.setId(null);
        booking.setRestaurant(restaurant);
        booking.setCreatedAt(LocalDateTime.now());
        booking.setStatus("Chờ xác nhận");

        List<BookingItem> pendingItems = new ArrayList<>();
        int totalAmount = 0;

        if (foodIds != null && quantities != null) {
            for (int i = 0; i < foodIds.size(); i++) {
                Integer quantity = quantities.get(i);

                if (quantity != null && quantity > 0) {
                    Food food = foodRepository.findById(foodIds.get(i))
                            .orElseThrow(() -> new RuntimeException("Không tìm thấy món ăn"));

                    BookingItem item = new BookingItem();
                    item.setFood(food);
                    item.setQuantity(quantity);
                    item.setPrice(food.getPrice());

                    totalAmount += food.getPrice() * quantity;

                    pendingItems.add(item);
                }
            }
        }

        if (totalAmount == 0) {
            totalAmount = 500000;
        }

        booking.setTotalAmount(totalAmount);

        session.setAttribute("pendingBooking", booking);
        session.setAttribute("pendingBookingItems", pendingItems);

        return "redirect:/payment/vnpay";
    }
    @GetMapping("/booking/confirm/{id}")
    public String confirmBooking(@PathVariable Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        if (!"Chờ xác nhận".equals(booking.getStatus())) {
            return "redirect:/manager/bookings";
        }

        booking.setStatus("Đã xác nhận");
        bookingRepository.save(booking);

        emailService.sendBookingConfirmedToCustomer(booking);

        return "redirect:/manager/bookings";
    }

    @GetMapping("/booking/reject/{id}")
    public String rejectBooking(@PathVariable Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        if (!"Chờ xác nhận".equals(booking.getStatus())) {
            return "redirect:/manager/bookings";
        }

        booking.setStatus("Đã từ chối");
        bookingRepository.save(booking);

        emailService.sendBookingRejectedToCustomer(booking);

        return "redirect:/manager/bookings";
    }
}