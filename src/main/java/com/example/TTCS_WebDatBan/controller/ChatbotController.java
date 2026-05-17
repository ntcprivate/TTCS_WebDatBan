package com.example.TTCS_WebDatBan.controller;

import com.example.TTCS_WebDatBan.service.ChatbotService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    private final ChatbotService chatbotService;

    public ChatbotController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping
    public Map<String, String> chat(@RequestBody Map<String, String> body) {
        String message = body.getOrDefault("message", "");

        if (message.trim().isEmpty()) {
            return Map.of("reply", "Bạn muốn mình tư vấn nhà hàng như thế nào?");
        }

        String reply = chatbotService.ask(message);
        return Map.of("reply", reply);
    }
}