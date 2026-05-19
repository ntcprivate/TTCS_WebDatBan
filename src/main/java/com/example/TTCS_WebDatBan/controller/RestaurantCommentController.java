package com.example.TTCS_WebDatBan.controller;

import com.example.TTCS_WebDatBan.entity.Restaurant;
import com.example.TTCS_WebDatBan.entity.RestaurantComment;
import com.example.TTCS_WebDatBan.entity.User;
import com.example.TTCS_WebDatBan.repository.RestaurantCommentRepository;
import com.example.TTCS_WebDatBan.repository.RestaurantRepository;
import com.example.TTCS_WebDatBan.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class RestaurantCommentController {

    private final RestaurantCommentRepository commentRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public RestaurantCommentController(RestaurantCommentRepository commentRepository,
                                       RestaurantRepository restaurantRepository,
                                       UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/restaurants/{restaurantId}/comments")
    public String addComment(@PathVariable Long restaurantId,
                             @RequestParam String content,
                             @RequestParam(required = false) Long parentId,
                             Authentication authentication) {

        if (authentication == null) {
            return "redirect:/login";
        }

        String phone = authentication.getName();

        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        RestaurantComment comment = new RestaurantComment();

        comment.setUser(user);
        comment.setRestaurant(restaurant);

        if (parentId != null) {
            RestaurantComment parent = commentRepository.findById(parentId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy comment cha"));

            if (parent.getParent() != null) {
                content = "@" + parent.getUser().getFullName() + " " + content;
                parent = parent.getParent();
            }

            comment.setParent(parent);
        }

        comment.setContent(content);

        commentRepository.save(comment);

        return "redirect:/restaurants/" + restaurantId;
    }
}