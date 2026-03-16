package com.museum.ticketing.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.museum.ticketing.entity.*;
import com.museum.ticketing.repository.*;
import java.time.LocalDateTime;
import java.util.*;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * OpenAI-Enhanced Chatbot Service
 * 
 * This service integrates with OpenAI's GPT API for intelligent, context-aware 
 * chatbot responses. Falls back to rule-based system if API key not configured.
 * 
 * To use: 
 * 1. Get API key from https://platform.openai.com/api-keys
 * 2. Add to application.yml:
 *    openai:
 *      api-key: sk_xxxxxxxxxxxx
 *      model: gpt-3.5-turbo
 *      enabled: true
 */
@Service
public class OpenAIEnhancedChatbotService {

    @Autowired
    private ChatConversationRepository conversationRepository;
    
    @Autowired
    private ChatMessageRepository messageRepository;
    
    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private NLPService nlpService;

    @Value("${openai.api-key:}")
    private String openaiApiKey;
    
    @Value("${openai.model:gpt-3.5-turbo}")
    private String openaiModel;
    
    @Value("${openai.enabled:false}")
    private boolean openaiEnabled;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();
    
    // OpenAI API endpoint
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";

    /**
     * Process user message with intelligent AI response
     */
    public String processMessageWithAI(String sessionId, String message, String language) {
        ChatConversation conversation = getOrCreateConversation(sessionId, language);
        
        // Save user message
        ChatMessage userMessage = new ChatMessage(conversation, message, ChatMessage.MessageType.USER);
        messageRepository.save(userMessage);
        
        String response;
        
        if (openaiEnabled && isApiKeyValid()) {
            // Use GPT-powered response
            response = generateAIResponse(conversation, message, language);
        } else {
            // Fallback to rule-based system
            response = generateRuleBasedResponse(conversation, message, language);
        }
        
        // Save bot response
        ChatMessage botMessage = new ChatMessage(conversation, response, ChatMessage.MessageType.BOT);
        messageRepository.save(botMessage);
        
        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);
        
        return response;
    }

    /**
     * Generate response using OpenAI GPT
     */
    private String generateAIResponse(ChatConversation conversation, String message, String language) {
        try {
            // Build context with available tickets and recent conversation
            String context = buildConversationContext(conversation, language);
            
            // Create system prompt
            String systemPrompt = buildSystemPrompt(language);
            
            // Call OpenAI API
            String aiResponse = callOpenAIAPI(systemPrompt, context, message);
            
            return aiResponse != null ? aiResponse : generateRuleBasedResponse(conversation, message, language);
            
        } catch (Exception e) {
            System.err.println("OpenAI API error: " + e.getMessage());
            // Fallback to rule-based response on any error
            return generateRuleBasedResponse(conversation, message, language);
        }
    }

    /**
     * Call OpenAI Chat Completion API
     */
    private String callOpenAIAPI(String systemPrompt, String context, String userMessage) throws Exception {
        // Build request payload
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", openaiModel);
        payload.put("temperature", 0.7);
        payload.put("max_tokens", 500);
        
        // Build messages array
        List<Map<String, String>> messages = new ArrayList<>();
        
        // System message with context
        Map<String, String> systemMsg = new LinkedHashMap<>();
        systemMsg.put("role", "system");
        systemMsg.put("content", systemPrompt + "\n\n" + context);
        messages.add(systemMsg);
        
        // User message
        Map<String, String> userMsg = new LinkedHashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        messages.add(userMsg);
        
        payload.put("messages", messages);
        
        // Create HTTP request
        String jsonPayload = objectMapper.writeValueAsString(payload);
        
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(OPENAI_API_URL))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + openaiApiKey)
            .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
            .build();
        
        // Send request
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            // Parse response
            Map<String, Object> responseBody = objectMapper.readValue(response.body(), Map.class);
            List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
            
            if (choices != null && !choices.isEmpty()) {
                Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                return (String) message.get("content");
            }
        } else {
            System.err.println("OpenAI API error: " + response.statusCode() + " - " + response.body());
        }
        
        return null;
    }

    /**
     * Build system prompt for the AI
     */
    private String buildSystemPrompt(String language) {
        if ("es".equals(language)) {
            return "Eres un asistente de servicio al cliente para un museo de ciencias. " +
                   "Ayudas a los visitantes a reservar entradas, brindas información sobre horarios, " +
                   "precios y características del museo. Responde de manera amigable y profesional. " +
                   "Si el usuario pregunta sobre reservas, proporciona detalles claros sobre precios y disponibilidad.";
        } else if ("fr".equals(language)) {
            return "Vous êtes un assistant service client pour un musée des sciences. " +
                   "Vous aidez les visiteurs à réserver des billets, à obtenir des informations sur les horaires, " +
                   "les prix et les caractéristiques du musée. Répondez de manière amicale et professionnelle. " +
                   "Si l'utilisateur demande des réservations, fournissez des détails clairs sur les prix et la disponibilité.";
        } else if ("hi".equals(language)) {
            return "आप एक विज्ञान संग्रहालय के लिए ग्राहक सेवा सहायक हैं। " +
                   "आप आगंतुकों को टिकट बुक करने, समय, कीमत और संग्रहालय की सुविधाओं के बारे में जानकारी प्रदान करने में मदद करते हैं। " +
                   "मित्रवत और पेशेवर तरीके से जवाब दें। अगर उपयोगकर्ता बुकिंग के बारे में पूछे, तो कीमत और उपलब्धता के बारे में स्पष्ट विवरण प्रदान करें।";
        } else {
            return "You are a customer service assistant for a science museum. " +
                   "You help visitors book tickets, provide information about hours, prices, and museum features. " +
                   "Answer in a friendly and professional manner. " +
                   "When users ask about bookings, provide clear details about prices and availability. " +
                   "Be concise and helpful.";
        }
    }

    /**
     * Build context with ticket information and conversation history
     */
    private String buildConversationContext(ChatConversation conversation, String language) {
        StringBuilder context = new StringBuilder();
        
        // Add available tickets
        List<Ticket> availableTickets = ticketRepository.findAvailableTickets();
        
        if ("es".equals(language)) {
            context.append("ENTRADAS DISPONIBLES:\n");
        } else if ("fr".equals(language)) {
            context.append("BILLETS DISPONIBLES:\n");
        } else if ("hi".equals(language)) {
            context.append("उपलब्ध टिकट:\n");
        } else {
            context.append("AVAILABLE TICKETS:\n");
        }
        
        for (Ticket ticket : availableTickets) {
            context.append("- ").append(ticket.getName())
                   .append(" ($").append(ticket.getPrice())
                   .append(", ").append(ticket.getAvailableQuantity()).append(" available)\n");
        }
        
        // Add recent conversation history
        List<ChatMessage> recentMessages = messageRepository.findByConversationOrderByCreatedAtAsc(conversation);
        if (recentMessages.size() > 2) {
            context.append("\nRECENT CONVERSATION CONTEXT:\n");
            recentMessages.stream().skip(Math.max(0, recentMessages.size() - 6))
                .forEach(msg -> context.append(msg.getType() + ": " + msg.getMessage()).append("\n"));
        }
        
        return context.toString();
    }

    /**
     * Fallback rule-based response generation
     */
    private String generateRuleBasedResponse(ChatConversation conversation, String message, String language) {
        String intent = nlpService.detectIntent(message, language);
        
        switch (intent) {
            case "greeting":
                return getLocalizedResponse("greeting", language);
            case "ticket_inquiry":
                return handleTicketInquiry(language);
            case "booking_request":
                return handleBookingRequest(message, language);
            case "price_inquiry":
                return handlePriceInquiry(language);
            case "help":
                return getLocalizedResponse("help", language);
            default:
                return getLocalizedResponse("default", language);
        }
    }

    private String handleTicketInquiry(String language) {
        List<Ticket> tickets = ticketRepository.findAvailableTickets();
        StringBuilder response = new StringBuilder();
        
        for (Ticket ticket : tickets) {
            response.append("🎫 ").append(ticket.getName())
                   .append(" - $").append(ticket.getPrice())
                   .append("\n");
        }
        
        return response.toString();
    }

    private String handleBookingRequest(String message, String language) {
        return "To complete your booking, please visit our booking page at http://localhost:3000/booking";
    }

    private String handlePriceInquiry(String language) {
        List<Ticket> tickets = ticketRepository.findAvailableTickets();
        StringBuilder response = new StringBuilder();
        
        for (Ticket ticket : tickets) {
            response.append("💰 ").append(ticket.getName())
                   .append(": $").append(ticket.getPrice()).append("\n");
        }
        
        return response.toString();
    }

    private String getLocalizedResponse(String key, String language) {
        // Implement localized responses
        if ("greeting".equals(key)) {
            return "Hello! How can I help you today?";
        }
        if ("help".equals(key)) {
            return "I can help with tickets, prices, availability, and bookings.";
        }
        return "I'm here to assist you!";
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

    private boolean isApiKeyValid() {
        return openaiApiKey != null && !openaiApiKey.isEmpty() && openaiApiKey.startsWith("sk-");
    }
}
