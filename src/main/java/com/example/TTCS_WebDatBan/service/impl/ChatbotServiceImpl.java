package com.example.TTCS_WebDatBan.service.impl;

import com.example.TTCS_WebDatBan.entity.Restaurant;
import com.example.TTCS_WebDatBan.repository.RestaurantRepository;
import com.example.TTCS_WebDatBan.service.ChatbotService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class ChatbotServiceImpl implements ChatbotService {

    private final RestaurantRepository restaurantRepository;
    private final RestClient restClient = RestClient.create();

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    public ChatbotServiceImpl(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    @Override
    public String ask(String message) {
        List<Restaurant> restaurants =
                restaurantRepository.findByVisibleTrueAndLockedFalse()
                        .stream()
                        .filter(r -> "APPROVED".equals(r.getApprovalStatus()))
                        .limit(20)
                        .toList();

        StringBuilder restaurantData = new StringBuilder();

        for (Restaurant r : restaurants) {
            restaurantData.append("- Tên: ").append(value(r.getName()))
                    .append(", thành phố: ").append(value(r.getCity()))
                    .append(", địa chỉ: ").append(value(r.getAddress()))
                    .append(", loại ẩm thực: ").append(value(r.getCuisineType()))
                    .append(", phục vụ: ").append(value(r.getServiceType()))
                    .append(", giờ mở cửa: ").append(value(r.getOpeningHours()))
                    .append(", khoảng giá: ").append(value(r.getPriceRange()))
                    .append(", sức chứa: ").append(value(r.getCapacity()))
                    .append(", mô tả: ").append(value(r.getDescription()))
                    .append(", link xem chi tiết: /restaurants/")
                    .append(r.getId())
                    .append("\n");
        }

        String prompt = """
            Bạn là chatbot tư vấn nhà hàng cho website WebDatBan.

            QUY TẮC BẮT BUỘC:
            - Bạn CHỈ trả lời các câu hỏi liên quan đến nhà hàng, món ăn, đặt bàn, giá tiền, khu vực ăn uống hoặc tư vấn đi ăn.
            - Nếu người dùng hỏi ngoài chủ đề như tình yêu, học tập, lập trình, chính trị, đời sống cá nhân hoặc câu hỏi linh tinh, hãy trả lời đúng câu này:
              "Mình là chatbot tư vấn nhà hàng của WebDatBan 😊 Mình chỉ hỗ trợ tìm nhà hàng, món ăn và đặt bàn thôi nhé."
            - Chỉ gợi ý nhà hàng có trong dữ liệu bên dưới.
            - Không bịa nhà hàng ngoài danh sách.
            - Không nhắc đến nhà hàng nếu câu hỏi không liên quan đến ăn uống/đặt bàn.
            - Trả lời ngắn gọn, thân thiện, dễ đọc.
            - Khi gợi ý nhà hàng, hãy hiển thị tối đa 3 nhà hàng phù hợp nhất.
            - Mỗi nhà hàng cần có:
              + Tên nhà hàng
              + Địa chỉ
              + Loại ẩm thực
              + Mô hình phục vụ
              + Khoảng giá
              + Giờ mở cửa
              + Link xem chi tiết

            Dữ liệu nhà hàng:
            %s

            Câu hỏi của khách:
            %s
            """.formatted(restaurantData, message);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                )
        );

        try {
            Map response = restClient.post()
                    .uri(apiUrl)
                    .header("x-goog-api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            List candidates = (List) response.get("candidates");
            Map candidate = (Map) candidates.get(0);
            Map content = (Map) candidate.get("content");
            List parts = (List) content.get("parts");
            Map part = (Map) parts.get(0);

            String reply = part.get("text").toString();

            return reply
                    .replace("**", "")
                    .replace("*", "")
                    .replace("\n", "<br>");

        } catch (Exception e) {
            return "Xin lỗi, hiện tại chatbot chưa thể trả lời. Bạn vui lòng thử lại sau nhé.";
        }
    }
    private String value(Object value) {
        if (value == null || value.toString().isBlank()) {
            return "Chưa cập nhật";
        }

        return value.toString();
    }
}