package com.example.TTCS_WebDatBan.controller.customer;

import com.example.TTCS_WebDatBan.repository.BookingRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.example.TTCS_WebDatBan.entity.Booking;
import org.springframework.web.bind.annotation.PathVariable;
import com.example.TTCS_WebDatBan.entity.Booking;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class CustomerBookingController {

    private final BookingRepository bookingRepository;

    public CustomerBookingController(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @GetMapping("/customer/bookings")
    public String myBookings(Authentication authentication, Model model) {
        String phone = authentication.getName();

        model.addAttribute(
                "bookings",
                bookingRepository.findByCustomerPhoneOrderByCreatedAtDesc(phone)
        );

        return "customer/bookings";
    }
    @GetMapping("/customer/bookings/{id}")
    public String bookingDetail(@PathVariable Long id,
                                Authentication authentication,
                                Model model) {

        String phone = authentication.getName();

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        if (!booking.getCustomerPhone().equals(phone)) {
            return "error/403";
        }

        model.addAttribute("booking", booking);

        return "customer/booking-detail";
    }
    @PostMapping("/customer/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable Long id,
                                Authentication authentication) {

        String phone = authentication.getName();

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        if (!booking.getCustomerPhone().equals(phone)) {
            return "error/403";
        }

        if (!"Chờ xác nhận".equals(booking.getStatus())) {
            return "redirect:/customer/bookings/" + id;
        }

        booking.setStatus("Đã hủy");
        bookingRepository.save(booking);

        return "redirect:/customer/bookings/" + id;
    }
}