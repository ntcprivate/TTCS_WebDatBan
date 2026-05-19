package com.example.TTCS_WebDatBan.controller;

import com.example.TTCS_WebDatBan.entity.Booking;
import com.example.TTCS_WebDatBan.entity.RestaurantComment;
import com.example.TTCS_WebDatBan.entity.User;
import com.example.TTCS_WebDatBan.repository.BookingRepository;
import com.example.TTCS_WebDatBan.repository.RestaurantCommentRepository;
import com.example.TTCS_WebDatBan.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class BookingReviewController {

    private final BookingRepository bookingRepository;
    private final RestaurantCommentRepository commentRepository;
    private final UserRepository userRepository;

    public BookingReviewController(BookingRepository bookingRepository,
                                   RestaurantCommentRepository commentRepository,
                                   UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/bookings/{id}/review")
    public String reviewForm(@PathVariable Long id,
                             Authentication authentication,
                             Model model) {

        if (authentication == null) {
            return "redirect:/login";
        }

        String phone = authentication.getName();

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        if (!phone.equals(booking.getCustomerPhone())) {
            return "error/403";
        }

        if (!"Đã hoàn thành".equals(booking.getStatus())) {
            return "redirect:/customer/bookings";
        }

        if (Boolean.TRUE.equals(booking.getReviewed())) {
            return "redirect:/customer/bookings";
        }

        model.addAttribute("booking", booking);

        return "customer/review-booking";
    }

    @PostMapping("/bookings/{id}/review")
    public String submitReview(@PathVariable Long id,
                               @RequestParam Integer rating,
                               @RequestParam String content,
                               Authentication authentication) {

        if (authentication == null) {
            return "redirect:/login";
        }

        String phone = authentication.getName();

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy booking"));

        if (!phone.equals(booking.getCustomerPhone())) {
            return "error/403";
        }

        if (!"Đã hoàn thành".equals(booking.getStatus())) {
            return "redirect:/customer/bookings";
        }

        if (Boolean.TRUE.equals(booking.getReviewed())) {
            return "redirect:/customer/bookings";
        }

        if (rating < 1 || rating > 5) {
            throw new RuntimeException("Số sao không hợp lệ");
        }

        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        RestaurantComment comment = new RestaurantComment();
        comment.setUser(user);
        comment.setRestaurant(booking.getRestaurant());
        comment.setBooking(booking);
        comment.setRating(rating);
        comment.setContent(content);

        commentRepository.save(comment);

        booking.setReviewed(true);
        bookingRepository.save(booking);

        return "redirect:/restaurants/" + booking.getRestaurant().getId() + "#comments";
    }
}