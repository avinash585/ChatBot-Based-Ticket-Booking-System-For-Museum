package com.museum.ticketing.controller;

import com.museum.ticketing.service.ChatbotService;
import com.museum.ticketing.service.ChatbotBookingService;
import com.museum.ticketing.service.GroqChatbotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/chatbot")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:3002"}, allowCredentials = "true")
public class ChatbotController {

    @Autowired
    private ChatbotService chatbotService;
    
    @Autowired
    private ChatbotBookingService chatbotBookingService;
    
    @Autowired(required = false)
    private GroqChatbotService groqChatbotService;
    
    @Value("${groq.enabled:false}")
    private boolean groqEnabled;

    @PostMapping("/message")
    public ResponseEntity<Map<String, Object>> sendMessage(@RequestBody ChatRequest request) {
        try {
            String sessionId = request.getSessionId();
            if (sessionId == null || sessionId.isEmpty()) {
                sessionId = UUID.randomUUID().toString();
            }
            
            String message = request.getMessage();
            String language = request.getLanguage() != null ? request.getLanguage() : "en";
            
            Map<String, Object> response = new HashMap<>();
            
            // Check if booking is in progress
            if (chatbotBookingService.isBookingInProgress(sessionId)) {
                // Handle booking flow
                Map<String, Object> bookingResponse = chatbotBookingService.processBookingMessage(sessionId, message, language);
                response.putAll(bookingResponse);
                response.put("sessionId", sessionId);
                return ResponseEntity.ok(response);
            }
            
            // Check if user wants to start booking
            String lowerMessage = message.toLowerCase();
            if (lowerMessage.contains("book") && (lowerMessage.contains("ticket") || lowerMessage.contains("tickets"))) {
                Map<String, Object> bookingResponse = chatbotBookingService.startBooking(sessionId, language);
                response.putAll(bookingResponse);
                response.put("sessionId", sessionId);
                return ResponseEntity.ok(response);
            }
            
            // Regular chatbot response
            String botResponse;
            if (groqEnabled && groqChatbotService != null) {
                botResponse = groqChatbotService.processMessage(sessionId, message, language);
            } else {
                botResponse = chatbotService.processMessage(sessionId, message, language);
            }
            
            response.put("message", botResponse);
            response.put("sessionId", sessionId);
            response.put("needsInput", false);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", "Sorry, I encountered an error. Please try again.");
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.ok(errorResponse);
        }
    }
    
    @PostMapping("/cancel-booking")
    public ResponseEntity<Map<String, String>> cancelBooking(@RequestBody Map<String, String> request) {
        String sessionId = request.get("sessionId");
        chatbotBookingService.cancelBooking(sessionId);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Booking cancelled. How else can I help you?");
        return ResponseEntity.ok(response);
    }

    public static class ChatRequest {
        private String sessionId;
        private String message;
        private String language;
        
        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        
        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }
    }

    public static class ChatResponse {
        private String message;
        private boolean success;
        private long timestamp;
        private String engine;
        
        public ChatResponse(String message, boolean success, String engine) {
            this.message = message;
            this.success = success;
            this.timestamp = System.currentTimeMillis();
            this.engine = engine;
        }
        
        public String getMessage() { return message; }
        public boolean isSuccess() { return success; }
        public long getTimestamp() { return timestamp; }
        public String getEngine() { return engine; }
    }
}
