//package com.example.TTCS_WebDatBan.service;
//
//import com.example.TTCS_WebDatBan.entity.Restaurant;
//import com.example.TTCS_WebDatBan.repository.RestaurantRepository;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//public class ChatbotServiceImpl implements ChatbotService {
//
//    private final RestaurantRepository restaurantRepository;
//
//    public ChatbotServiceImpl(RestaurantRepository restaurantRepository) {
//        this.restaurantRepository = restaurantRepository;
//    }
//
//    @Override
//    public String ask(String message) {
//        String text = normalize(message);
//
//        if (!isRestaurantIntent(text)) {
//            return "Mình là trợ lý tư vấn nhà hàng của WebDatBan 😊<br>" +
//                    "Mình có thể giúp bạn tìm nhà hàng theo món ăn, giá tiền, khu vực hoặc nhu cầu đặt bàn.<br><br>" +
//                    "Ví dụ: <b>Tôi muốn ăn BBQ khoảng 300k ở Hà Nội</b>";
//        }
//        String city = detectCity(text);
//        String cuisineType = detectCuisineType(text);
//        String serviceType = detectServiceType(text);
//        String priceRange = detectPriceRange(text);
//
//        List<Restaurant> restaurants =
//                restaurantRepository
//                        .findByCityContainingAndCuisineTypeContainingAndServiceTypeContainingAndPriceRangeContainingAndVisibleTrueAndLockedFalse(
//                                city,
//                                cuisineType,
//                                serviceType,
//                                priceRange
//                        );
//
//        restaurants = restaurants.stream()
//                .filter(r -> "APPROVED".equals(r.getApprovalStatus()))
//                .limit(5)
//                .toList();
//
//        if (restaurants.isEmpty()) {
//            return "Mình chưa tìm thấy nhà hàng phù hợp với yêu cầu của bạn. Bạn có thể thử tìm theo thành phố, loại ẩm thực hoặc khoảng giá khác nhé.";
//        }
//
//        StringBuilder reply = new StringBuilder();
//
//        reply.append("Mình tìm thấy ")
//                .append(restaurants.size())
//                .append(" nhà hàng phù hợp với yêu cầu của bạn:<br><br>");
//
//        for (Restaurant r : restaurants) {
//            reply.append("🍽️ <b>")
//                    .append(r.getName())
//                    .append("</b><br>");
//
//            reply.append("📍 Địa chỉ: ")
//                    .append(r.getAddress())
//                    .append(", ")
//                    .append(r.getCity())
//                    .append("<br>");
//
//            reply.append("🥘 Loại ẩm thực: ")
//                    .append(r.getCuisineType())
//                    .append("<br>");
//
//            reply.append("👨‍👩‍👧 Mô hình: ")
//                    .append(r.getServiceType())
//                    .append("<br>");
//
//            reply.append("💰 Khoảng giá: ")
//                    .append(r.getPriceRange())
//                    .append("<br>");
//
//            reply.append("🕒 Giờ mở cửa: ")
//                    .append(r.getOpeningHours() == null || r.getOpeningHours().isBlank()
//                            ? "Chưa cập nhật"
//                            : r.getOpeningHours())
//                    .append("<br>");
//
//            reply.append("<br>")
//                    .append("<a href='/restaurants/")
//                    .append(r.getId())
//                    .append("' class='chatbot-link'>Xem chi tiết / Đặt bàn</a>");
//
//            reply.append("<br><br>");
//        }
//
//        return reply.toString();
//    }
//
//    private String normalize(String message) {
//        return message == null
//                ? ""
//                : message.toLowerCase()
//                .replace("đ", "d")
//                .replace("á", "a")
//                .replace("à", "a")
//                .replace("ả", "a")
//                .replace("ã", "a")
//                .replace("ạ", "a")
//                .replace("ă", "a")
//                .replace("ắ", "a")
//                .replace("ằ", "a")
//                .replace("ẳ", "a")
//                .replace("ẵ", "a")
//                .replace("ặ", "a")
//                .replace("â", "a")
//                .replace("ấ", "a")
//                .replace("ầ", "a")
//                .replace("ẩ", "a")
//                .replace("ẫ", "a")
//                .replace("ậ", "a")
//                .replace("é", "e")
//                .replace("è", "e")
//                .replace("ẻ", "e")
//                .replace("ẽ", "e")
//                .replace("ẹ", "e")
//                .replace("ê", "e")
//                .replace("ế", "e")
//                .replace("ề", "e")
//                .replace("ể", "e")
//                .replace("ễ", "e")
//                .replace("ệ", "e")
//                .replace("í", "i")
//                .replace("ì", "i")
//                .replace("ỉ", "i")
//                .replace("ĩ", "i")
//                .replace("ị", "i")
//                .replace("ó", "o")
//                .replace("ò", "o")
//                .replace("ỏ", "o")
//                .replace("õ", "o")
//                .replace("ọ", "o")
//                .replace("ô", "o")
//                .replace("ố", "o")
//                .replace("ồ", "o")
//                .replace("ổ", "o")
//                .replace("ỗ", "o")
//                .replace("ộ", "o")
//                .replace("ơ", "o")
//                .replace("ớ", "o")
//                .replace("ờ", "o")
//                .replace("ở", "o")
//                .replace("ỡ", "o")
//                .replace("ợ", "o")
//                .replace("ú", "u")
//                .replace("ù", "u")
//                .replace("ủ", "u")
//                .replace("ũ", "u")
//                .replace("ụ", "u")
//                .replace("ư", "u")
//                .replace("ứ", "u")
//                .replace("ừ", "u")
//                .replace("ử", "u")
//                .replace("ữ", "u")
//                .replace("ự", "u")
//                .replace("ý", "y")
//                .replace("ỳ", "y")
//                .replace("ỷ", "y")
//                .replace("ỹ", "y")
//                .replace("ỵ", "y");
//    }
//
//    private String detectCity(String text) {
//        if (text.contains("ha noi") || text.contains("hanoi")) return "Hà Nội";
//        if (text.contains("ho chi minh") || text.contains("sai gon") || text.contains("hcm")) return "Hồ Chí Minh";
//        if (text.contains("can tho")) return "Cần Thơ";
//        if (text.contains("hai phong")) return "Hải Phòng";
//        if (text.contains("bac ninh")) return "Bắc Ninh";
//        if (text.contains("lang son")) return "Lạng Sơn";
//        if (text.contains("nam dinh")) return "Nam Định";
//        if (text.contains("da nang")) return "Đà Nẵng";
//        return "";
//    }
//
//    private String detectCuisineType(String text) {
//        if (text.contains("lau")) return "Lẩu";
//        if (text.contains("bbq") || text.contains("nuong")) return "BBQ";
//        if (text.contains("hai san")) return "Hải sản";
//        if (text.contains("buffet")) return "Buffet";
//        if (text.contains("chay")) return "Nhà hàng chay";
//        if (text.contains("pizza")) return "Pizza";
//        if (text.contains("mon au") || text.contains("do au")) return "Món Âu";
//        return "";
//    }
//
//    private String detectServiceType(String text) {
//        if (text.contains("gia dinh")) return "Gia đình";
//        if (text.contains("bang chuyen")) return "Băng chuyền";
//        if (text.contains("tu phuc vu")) return "Tự phục vụ";
//        if (text.contains("cao cap") || text.contains("sang trong")) return "Cao cấp";
//        if (text.contains("san vuon")) return "Sân vườn";
//        return "";
//    }
//
//    private String detectPriceRange(String text) {
//        if (text.contains("50k") || text.contains("duoi 100")) return "50k - 100k";
//        if (text.contains("100k") || text.contains("200k")) return "100k - 200k";
//        if (text.contains("300k")) return "200k - 300k";
//        if (text.contains("400k")) return "300k - 400k";
//        if (text.contains("500k")) return "400k - 500k";
//        if (text.contains("tren 500") || text.contains("500k+")) return "500k+";
//        return "";
//    }
//    private boolean isRestaurantIntent(String text) {
//        return text.contains("an")
//                || text.contains("nha hang")
//                || text.contains("quan")
//                || text.contains("dat ban")
//                || text.contains("dat cho")
//                || text.contains("mon")
//                || text.contains("lau")
//                || text.contains("bbq")
//                || text.contains("nuong")
//                || text.contains("hai san")
//                || text.contains("buffet")
//                || text.contains("pizza")
//                || text.contains("gia dinh")
//                || text.contains("sinh nhat")
//                || text.contains("hen ho")
//                || text.contains("di choi")
//                || text.contains("bao nhieu")
//                || text.contains("khoang gia")
//                || text.contains("re")
//                || text.contains("sang trong");
//    }
//}