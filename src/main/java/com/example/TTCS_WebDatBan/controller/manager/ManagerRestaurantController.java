package com.example.TTCS_WebDatBan.controller.manager;

import com.example.TTCS_WebDatBan.entity.Restaurant;
import com.example.TTCS_WebDatBan.repository.RestaurantRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import com.example.TTCS_WebDatBan.entity.Food;
import com.example.TTCS_WebDatBan.repository.FoodRepository;
import com.example.TTCS_WebDatBan.entity.Booking;
import com.example.TTCS_WebDatBan.repository.BookingRepository;
import com.example.TTCS_WebDatBan.entity.User;
import com.example.TTCS_WebDatBan.repository.UserRepository;
import org.springframework.web.multipart.MultipartFile;
import com.example.TTCS_WebDatBan.service.EmailService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.util.UUID;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class ManagerRestaurantController {

    private final RestaurantRepository restaurantRepository;
    private final FoodRepository foodRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public ManagerRestaurantController(RestaurantRepository restaurantRepository,
                                       FoodRepository foodRepository,
                                       BookingRepository bookingRepository,
                                       UserRepository userRepository,
                                       EmailService emailService) {
        this.restaurantRepository = restaurantRepository;
        this.foodRepository = foodRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    @GetMapping("/manager/restaurants")
    public String restaurants(Authentication authentication, Model model) {
        String phone = authentication.getName();

        List<Restaurant> restaurants =
                restaurantRepository.findByManagerPhoneAndApprovalStatusNot(phone, "REJECTED");

        model.addAttribute("restaurants", restaurants);

        return "manager/restaurants";
    }

    @PostMapping("/manager/restaurants/{id}/toggle-visible")
    public String toggleVisible(@PathVariable Long id,
                                Authentication authentication) {
        String phone = authentication.getName();

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        if (!phone.equals(restaurant.getManagerPhone())) {
            return "error/403";
        }

        Boolean currentVisible = restaurant.getVisible();

        if (currentVisible == null || !currentVisible) {
            restaurant.setVisible(true);
        } else {
            restaurant.setVisible(false);
        }

        restaurantRepository.save(restaurant);

        return "redirect:/manager/restaurants";
    }
    @GetMapping("/manager/restaurants/{id}/edit")
    public String editRestaurant(@PathVariable Long id,
                                 Authentication authentication,
                                 Model model) {

        String phone = authentication.getName();

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        if (!phone.equals(restaurant.getManagerPhone())) {
            return "error/403";
        }

        model.addAttribute("restaurant", restaurant);

        return "manager/edit-restaurant";
    }
    @PostMapping("/manager/restaurants/{id}/edit")
    public String updateRestaurant(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam("imageFile") MultipartFile imageFile,
            @RequestParam String city,
            @RequestParam String address,
            @RequestParam String openTime,
            @RequestParam String closeTime,
            @RequestParam String priceRange,
            @RequestParam Integer capacity,
            @RequestParam String cuisineType,
            @RequestParam String serviceType,
            @RequestParam String description,
            Authentication authentication
    ) throws IOException {

        String phone = authentication.getName();

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        if (!phone.equals(restaurant.getManagerPhone())) {
            return "error/403";
        }

        restaurant.setName(name);
        restaurant.setCity(city);
        restaurant.setAddress(address);
        restaurant.setOpeningHours(openTime + " - " + closeTime);
        restaurant.setPriceRange(priceRange);
        restaurant.setCapacity(capacity);
        restaurant.setCuisineType(cuisineType);
        restaurant.setServiceType(serviceType);
        restaurant.setDescription(description);

        if (!imageFile.isEmpty()) {
            String uploadDir = "uploads/restaurants/";

            String oldImage = restaurant.getImage();

            String originalName = imageFile.getOriginalFilename();
            String extension = "";

            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(originalName.lastIndexOf("."));
            }

            String fileName = UUID.randomUUID() + extension;

            Path newImagePath = Paths.get(uploadDir + fileName);

            Files.createDirectories(newImagePath.getParent());
            Files.write(newImagePath, imageFile.getBytes());

            restaurant.setImage(fileName);

            if (oldImage != null
                    && !oldImage.isBlank()
                    && !oldImage.equals("default-restaurant.jpg")) {

                Path oldImagePath = Paths.get(uploadDir + oldImage);
                Files.deleteIfExists(oldImagePath);
            }
        }

        restaurantRepository.save(restaurant);

        return "redirect:/manager/restaurants";
    }
    @GetMapping("/manager/restaurants/{id}/foods")
    public String restaurantFoods(@PathVariable Long id,
                                  Authentication authentication,
                                  Model model) {

        String phone = authentication.getName();

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        if (!phone.equals(restaurant.getManagerPhone())) {
            return "error/403";
        }

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("foods", foodRepository.findByRestaurantId(id));

        return "manager/foods";
    }

    @GetMapping("/manager/restaurants/{id}/foods/create")
    public String createFoodForm(@PathVariable Long id,
                                 Authentication authentication,
                                 Model model) {

        String phone = authentication.getName();

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        if (!phone.equals(restaurant.getManagerPhone())) {
            return "error/403";
        }

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("food", new Food());

        return "manager/food-form";
    }

    @PostMapping("/manager/restaurants/{id}/foods/create")
    public String createFood(@PathVariable Long id,
                             @ModelAttribute Food food,
                             @RequestParam("imageFile") MultipartFile imageFile,
                             Authentication authentication) throws IOException {

        String phone = authentication.getName();

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        if (!phone.equals(restaurant.getManagerPhone())) {
            return "error/403";
        }

        food.setId(null);
        food.setRestaurant(restaurant);

        if (!imageFile.isEmpty()) {
            String uploadDir = "uploads/foods/";

            String originalName = imageFile.getOriginalFilename();
            String extension = "";

            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(originalName.lastIndexOf("."));
            }

            String fileName = UUID.randomUUID() + extension;

            Path path = Paths.get(uploadDir + fileName);

            Files.createDirectories(path.getParent());
            Files.write(path, imageFile.getBytes());

            food.setImage(fileName);
        } else {
            food.setImage("default-food.jpg");
        }

        foodRepository.save(food);

        return "redirect:/manager/restaurants/" + id + "/foods";
    }

    @PostMapping("/manager/restaurants/{restaurantId}/foods/{foodId}/delete")
    public String deleteFood(@PathVariable Long restaurantId,
                             @PathVariable Long foodId,
                             Authentication authentication) throws IOException {

        String phone = authentication.getName();

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy món ăn"));

        if (!phone.equals(restaurant.getManagerPhone())
                || !food.getRestaurant().getId().equals(restaurantId)) {
            return "error/403";
        }

        String image = food.getImage();

        if (image != null
                && !image.isBlank()
                && !image.equals("default-food.jpg")) {

            Path imagePath = Paths.get("uploads/foods/" + image);
            Files.deleteIfExists(imagePath);
        }

        foodRepository.delete(food);

        return "redirect:/manager/restaurants/" + restaurantId + "/foods";
    }
    @GetMapping("/manager/restaurants/{id}/video")
    public String videoForm(@PathVariable Long id,
                            Authentication authentication,
                            Model model) {

        String phone = authentication.getName();

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        if (!phone.equals(restaurant.getManagerPhone())) {
            return "error/403";
        }

        model.addAttribute("restaurant", restaurant);

        return "manager/video";
    }

    @PostMapping("/manager/restaurants/{id}/video")
    public String updateVideo(@PathVariable Long id,
                              @RequestParam String videoUrl,
                              Authentication authentication) {

        String phone = authentication.getName();

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        if (!phone.equals(restaurant.getManagerPhone())) {
            return "error/403";
        }

        if (videoUrl != null && !videoUrl.isBlank()) {
            videoUrl = convertYoutubeUrlToEmbed(videoUrl);
            restaurant.setVideoUrl(videoUrl);
        }

        restaurantRepository.save(restaurant);

        return "redirect:/manager/restaurants/" + id + "/video";
    }

    @PostMapping("/manager/restaurants/{id}/video/delete")
    public String deleteVideo(@PathVariable Long id,
                              Authentication authentication) {

        String phone = authentication.getName();

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        if (!phone.equals(restaurant.getManagerPhone())) {
            return "error/403";
        }

        restaurant.setVideoUrl(null);
        restaurantRepository.save(restaurant);

        return "redirect:/manager/restaurants/" + id + "/video";
    }

    private String convertYoutubeUrlToEmbed(String url) {
        if (url == null) {
            return null;
        }

        url = url.trim();

        if (url.contains("youtube.com/embed/")) {
            return url;
        }

        if (url.contains("youtube.com/watch?v=")) {
            String videoId = url.substring(url.indexOf("v=") + 2);

            if (videoId.contains("&")) {
                videoId = videoId.substring(0, videoId.indexOf("&"));
            }

            return "https://www.youtube.com/embed/" + videoId;
        }

        if (url.contains("youtu.be/")) {
            String videoId = url.substring(url.lastIndexOf("/") + 1);

            if (videoId.contains("?")) {
                videoId = videoId.substring(0, videoId.indexOf("?"));
            }

            return "https://www.youtube.com/embed/" + videoId;
        }

        return url;
    }
    @GetMapping("/manager/restaurants/{id}/bookings")
    public String restaurantBookings(@PathVariable Long id,
                                     @RequestParam(required = false) Integer month,
                                     @RequestParam(required = false) Integer year,
                                     Authentication authentication,
                                     Model model) {

        String phone = authentication.getName();

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà hàng"));

        boolean isOwnerManager = phone.equals(restaurant.getManagerPhone());

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (!isOwnerManager && !isAdmin) {
            return "error/403";
        }

        LocalDate now = LocalDate.now();

        int selectedMonth = month != null ? month : now.getMonthValue();
        int selectedYear = year != null ? year : now.getYear();

        List<Booking> bookings =
                bookingRepository.findByRestaurantIdOrderByCreatedAtDesc(id);

        long monthlyRevenue =
                bookingRepository.getRevenueByRestaurantIdAndMonth(
                        id,
                        selectedMonth,
                        selectedYear
                );

        model.addAttribute("monthlyRevenue", monthlyRevenue);
        model.addAttribute("selectedMonth", selectedMonth);
        model.addAttribute("selectedYear", selectedYear);

        model.addAttribute("restaurant", restaurant);
        model.addAttribute("bookings", bookings);

        return "manager/restaurant-bookings";
    }
    @GetMapping("/manager/restaurants/create")
    public String createRestaurantForm(Authentication authentication, Model model) {
        String phone = authentication.getName();

        User currentUser = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

        model.addAttribute("restaurant", new Restaurant());
        model.addAttribute("currentUser", currentUser);

        return "manager/restaurant-form";
    }
    @PostMapping("/manager/restaurants/create")
    public String createRestaurant(@ModelAttribute Restaurant restaurant,
                                   @RequestParam("imageFile") MultipartFile imageFile,
                                   @RequestParam String openTime,
                                   @RequestParam String closeTime,
                                   Authentication authentication) throws IOException {

        String phone = authentication.getName();

        User currentUser = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

        restaurant.setManagerPhone(phone);
        restaurant.setOwnerName(currentUser.getFullName());
        restaurant.setContactPhone(currentUser.getPhone());
        restaurant.setOwnerEmail(currentUser.getEmail());

        restaurant.setApprovalStatus("PENDING");
        restaurant.setVisible(false);
        restaurant.setLocked(true);
        restaurant.setFeatured(false);

        if (!imageFile.isEmpty()) {
            String uploadDir = "uploads/restaurants/";

            String originalName = imageFile.getOriginalFilename();
            String extension = "";

            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(originalName.lastIndexOf("."));
            }

            String fileName = UUID.randomUUID() + extension;

            Path path = Paths.get(uploadDir + fileName);

            Files.createDirectories(path.getParent());
            Files.write(path, imageFile.getBytes());

            restaurant.setImage(fileName);
        } else {
            restaurant.setImage("default-restaurant.jpg");
        }
        restaurant.setOpeningHours(openTime + " - " + closeTime);
        restaurantRepository.save(restaurant);
        emailService.sendRestaurantRegisterToAdmin(restaurant);
        return "redirect:/manager/restaurants";
    }
}