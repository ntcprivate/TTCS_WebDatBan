package com.example.TTCS_WebDatBan.controller;

import com.example.TTCS_WebDatBan.entity.Booking;
import com.example.TTCS_WebDatBan.repository.BookingRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class AdminBookingController {

    private final BookingRepository bookingRepository;

    public AdminBookingController(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @GetMapping("/admin/bookings")
    public String adminBookings(Model model) {
        List<Booking> bookings = bookingRepository.findAll();

        model.addAttribute("bookings", bookings);

        return "admin/bookings";
    }
}