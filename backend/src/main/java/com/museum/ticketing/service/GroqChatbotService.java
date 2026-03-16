package com.museum.ticketing.service;

import com.museum.ticketing.entity.*;
import com.museum.ticketing.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@ConditionalOnProperty(name = "groq.enabled", havingValue = "true")
public class GroqChatbotService {

    @Value("${groq.api-key}")
    private String apiKey;
    
    @Value("${groq.model}")
    private String model;
    
    @Value("${groq.base-url}")
    private String baseUrl;
    
    @Value("${groq.max-tokens:500}")
    private int maxTokens;
    
    @Value("${groq.temperature:0.7}")
    private double temperature;

    @Autowired
    private ChatConversationRepository conversationRepository;
    
    @Autowired
    private ChatMessageRepository messageRepository;
    
    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private NLPService nlpService;

    private final RestTemplate restTemplate = new RestTemplate();

    public String processMessage(String sessionId, String message, String language) {
        ChatConversation conversation = getOrCreateConversation(sessionId, language);
        
        // Save user message
        ChatMessage userMessage = new ChatMessage(conversation, message, ChatMessage.MessageType.USER);
        String intent = nlpService.detectIntent(message, language);
        userMessage.setIntent(intent);
        messageRepository.save(userMessage);
        
        // Generate response using Groq
        String response = generateGroqResponse(conversation, message, language);
        
        // Save bot response
        ChatMessage botMessage = new ChatMessage(conversation, response, ChatMessage.MessageType.BOT);
        messageRepository.save(botMessage);
        
        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);
        
        return response;
    }

    private String generateGroqResponse(ChatConversation conversation, String message, String language) {
        try {
            // Build context with museum and ticket data
            String systemPrompt = buildSystemPrompt(language);
            String contextData = buildContextData();
            
            // Prepare request
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("max_tokens", maxTokens);
            requestBody.put("temperature", temperature);
            
            List<Map<String, String>> messages = new ArrayList<>();
            
            // System message with context
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt + "\n\n" + contextData);
            messages.add(systemMessage);
            
            // Add conversation history (last 5 messages)
            List<ChatMessage> history = messageRepository.findByConversationOrderByCreatedAtAsc(conversation);
            int startIndex = Math.max(0, history.size() - 5);
            for (int i = startIndex; i < history.size(); i++) {
                ChatMessage msg = history.get(i);
                Map<String, String> historyMsg = new HashMap<>();
                historyMsg.put("role", msg.getType() == ChatMessage.MessageType.USER ? "user" : "assistant");
                historyMsg.put("content", msg.getMessage());
                messages.add(historyMsg);
            }
            
            // Current user message
            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", message);
            messages.add(userMessage);
            
            requestBody.put("messages", messages);
            
            // Make API call
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl + "/chat/completions",
                HttpMethod.POST,
                request,
                Map.class
            );
            
            // Extract response
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> firstChoice = choices.get(0);
                    Map<String, String> messageContent = (Map<String, String>) firstChoice.get("message");
                    return messageContent.get("content");
                }
            }
            
            return "I apologize, but I'm having trouble processing your request. Please try again.";
            
        } catch (Exception e) {
            System.err.println("Groq API Error: " + e.getMessage());
            return "I'm experiencing technical difficulties. Please try again in a moment.";
        }
    }

    private String buildSystemPrompt(String language) {
        String prompt = "You are a helpful museum ticketing assistant. ";
        
        switch (language) {
            case "es":
                prompt = "Eres un asistente útil de venta de entradas para museos. ";
                break;
            case "fr":
                prompt = "Vous êtes un assistant utile pour la billetterie des musées. ";
                break;
            case "hi":
                prompt = "आप एक सहायक संग्रहालय टिकट सहायक हैं। ";
                break;
        }
        
        prompt += "You help visitors with:\n" +
                  "- Finding museums by city, price, shows, or facilities\n" +
                  "- Providing museum information (hours, prices, contact)\n" +
                  "- Booking tickets\n" +
                  "- Answering questions about available tickets\n" +
                  "- General museum information\n\n" +
                  "Be friendly, concise, and helpful. Use emojis appropriately. " +
                  "When showing museum information, format it clearly with icons like 🏛️ 📍 🕒 💰 🎭 ✨ 📞";
        
        return prompt;
    }

    private String buildContextData() {
        StringBuilder context = new StringBuilder();
        
        // Add ticket information
        context.append("AVAILABLE TICKETS:\n");
        List<Ticket> tickets = ticketRepository.findAvailableTickets();
        for (Ticket ticket : tickets) {
            context.append("- ").append(ticket.getName())
                   .append(" ($").append(ticket.getPrice())
                   .append(", ").append(ticket.getAvailableQuantity()).append(" available)\n");
        }
        
        // Add museum count by city
        context.append("\nMUSEUMS BY CITY:\n");
        context.append("- Delhi: 15 museums\n");
        context.append("- Mumbai: 5 museums\n");
        context.append("- Kolkata: 4 museums\n");
        context.append("- Jaipur: 5 museums\n");
        context.append("- And more cities...\n");
        
        context.append("\nYou can search museums by:\n");
        context.append("- City (e.g., 'museums in Delhi')\n");
        context.append("- Price (e.g., 'free museums', 'cheap museums')\n");
        context.append("- Shows (e.g., 'museums with planetarium')\n");
        context.append("- Facilities (e.g., 'museums with parking')\n");
        
        return context.toString();
    }

    private ChatConversation getOrCreateConversation(String sessionId, String language) {
        return conversationRepository.findBySessionId(sessionId)
                .orElseGet(() -> {
                    ChatConversation conversation = new ChatConversation();
                    conversation.setSessionId(sessionId);
                    conversation.setLanguage(language);
                    return conversationRepository.save(conversation);
                });
    }
}
