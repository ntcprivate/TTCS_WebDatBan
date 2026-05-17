package com.example.TTCS_WebDatBan.controller.customer;

import com.example.TTCS_WebDatBan.entity.Booking;
import com.example.TTCS_WebDatBan.repository.BookingRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.example.TTCS_WebDatBan.repository.BookingItemRepository;

@Controller
public class PaymentResultController {

    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;

    public PaymentResultController(BookingRepository bookingRepository,
                                   BookingItemRepository bookingItemRepository) {
        this.bookingRepository = bookingRepository;
        this.bookingItemRepository = bookingItemRepository;
    }

    @GetMapping("/payment-success/{bookingId}")
    public String success(@PathVariable Long bookingId, Model model) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        model.addAttribute("booking", booking);
        model.addAttribute("items", bookingItemRepository.findByBookingId(bookingId));

        return "guest/payment-success";
    }

    @GetMapping("/payment-failed")
    public String failed() {
        return "guest/payment-failed";
    }
}