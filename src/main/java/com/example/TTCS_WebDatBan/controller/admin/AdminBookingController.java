package com.example.TTCS_WebDatBan.controller;

import com.example.TTCS_WebDatBan.entity.Booking;
import com.example.TTCS_WebDatBan.repository.BookingRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class AdminBookingController {

    private final BookingRepository bookingRepository;

    public AdminBookingController(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    @GetMapping("/admin/bookings")
    public String adminBookings(@RequestParam(defaultValue = "") String phone,
                                @RequestParam(defaultValue = "") String status,
                                @RequestParam(defaultValue = "") String date,
                                @RequestParam(defaultValue = "") String restaurantName,
                                Model model) {

        List<Booking> bookings = bookingRepository.findAll();

        if (!phone.isBlank()) {
            bookings = bookings.stream()
                    .filter(b -> b.getCustomerPhone() != null
                            && b.getCustomerPhone().contains(phone))
                    .toList();
        }

        if (!status.isBlank()) {
            bookings = bookings.stream()
                    .filter(b -> status.equals(b.getStatus()))
                    .toList();
        }

        if (!date.isBlank()) {
            bookings = bookings.stream()
                    .filter(b -> b.getBookingDate() != null
                            && b.getBookingDate().toString().equals(date))
                    .toList();
        }

        if (!restaurantName.isBlank()) {
            bookings = bookings.stream()
                    .filter(b -> b.getRestaurant() != null
                            && b.getRestaurant().getName() != null
                            && b.getRestaurant().getName()
                            .toLowerCase()
                            .contains(restaurantName.toLowerCase()))
                    .toList();
        }

        model.addAttribute("bookings", bookings);
        model.addAttribute("phone", phone);
        model.addAttribute("status", status);
        model.addAttribute("date", date);
        model.addAttribute("restaurantName", restaurantName);

        return "admin/bookings";
    }

    @PostMapping("/admin/bookings/{id}/confirm")
    public String confirm(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        if ("Chờ xác nhận".equals(booking.getStatus())) {
            booking.setStatus("Đã xác nhận");
            bookingRepository.save(booking);
        }

        return "redirect:/admin/bookings";
    }

    @PostMapping("/admin/bookings/{id}/reject")
    public String reject(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        if ("Chờ xác nhận".equals(booking.getStatus())) {
            booking.setStatus("Đã từ chối");
            bookingRepository.save(booking);
        }

        return "redirect:/admin/bookings";
    }

    @PostMapping("/admin/bookings/{id}/complete")
    public String complete(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        if ("Đã xác nhận".equals(booking.getStatus())) {
            booking.setStatus("Đã hoàn thành");
            bookingRepository.save(booking);
        }

        return "redirect:/admin/bookings";
    }

    @PostMapping("/admin/bookings/{id}/cancel")
    public String cancel(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        if ("Đã xác nhận".equals(booking.getStatus())) {
            booking.setStatus("Đã hủy");
            bookingRepository.save(booking);
        }

        return "redirect:/admin/bookings";
    }
}