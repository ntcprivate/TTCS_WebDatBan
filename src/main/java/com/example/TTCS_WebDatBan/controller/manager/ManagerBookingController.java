package com.example.TTCS_WebDatBan.controller.manager;

import com.example.TTCS_WebDatBan.entity.Booking;
import com.example.TTCS_WebDatBan.repository.BookingRepository;
import com.example.TTCS_WebDatBan.service.EmailService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.TTCS_WebDatBan.entity.Booking;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDate;
import java.util.List;

@Controller
public class ManagerBookingController {

    private final BookingRepository bookingRepository;
    private final EmailService emailService;

    public ManagerBookingController(BookingRepository bookingRepository,
                                    EmailService emailService) {
        this.bookingRepository = bookingRepository;
        this.emailService = emailService;
    }

    @GetMapping("/manager/bookings")
    public String bookings(@RequestParam(required = false, defaultValue = "") String phone,
                           @RequestParam(required = false, defaultValue = "") String status,
                           @RequestParam(required = false) String date,
                           Model model) {

        List<Booking> bookings;

        if (date != null && !date.isBlank()) {
            LocalDate bookingDate = LocalDate.parse(date);

            bookings = bookingRepository
                    .findByCustomerPhoneContainingAndStatusContainingAndBookingDateOrderByCreatedAtDesc(
                            phone,
                            status,
                            bookingDate
                    );
        } else {
            bookings = bookingRepository
                    .findByCustomerPhoneContainingAndStatusContainingOrderByCreatedAtDesc(
                            phone,
                            status
                    );
        }

        model.addAttribute("bookings", bookings);

        model.addAttribute("phone", phone);
        model.addAttribute("status", status);
        model.addAttribute("date", date);

        return "manager/bookings";
    }

    @PostMapping("/manager/bookings/{id}/confirm")
    public String confirm(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        booking.setStatus("Đã xác nhận");
        bookingRepository.save(booking);

        emailService.sendBookingConfirmedToCustomer(booking);

        return "redirect:/manager/bookings";
    }

    @PostMapping("/manager/bookings/{id}/reject")
    public String reject(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        booking.setStatus("Đã từ chối");
        bookingRepository.save(booking);

        emailService.sendBookingRejectedToCustomer(booking);

        return "redirect:/manager/bookings";
    }
    @PostMapping("/manager/bookings/{id}/cancel")
    public String cancel(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        if ("Đã xác nhận".equals(booking.getStatus())) {
            booking.setStatus("Đã hủy");
            bookingRepository.save(booking);
        }

        return "redirect:/manager/bookings";
    }
    @PostMapping("/manager/bookings/{id}/complete")
    public String completeBooking(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        booking.setStatus("Đã hoàn thành");
        bookingRepository.save(booking);

        return "redirect:/manager/bookings";
    }
}