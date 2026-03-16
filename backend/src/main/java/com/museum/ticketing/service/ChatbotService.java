package com.museum.ticketing.service;

import com.museum.ticketing.entity.*;
import com.museum.ticketing.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class ChatbotService {

    @Autowired
    private ChatConversationRepository conversationRepository;
    
    @Autowired
    private ChatMessageRepository messageRepository;
    
    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private MuseumService museumService;
    
    @Autowired
    private NLPService nlpService;

    private final Map<String, String> responses = new HashMap<>();
    
    public ChatbotService() {
        initializeResponses();
    }

    public String processMessage(String sessionId, String message, String language) {
        ChatConversation conversation = getOrCreateConversation(sessionId, language);
        
        // Process intent
        String intent = nlpService.detectIntent(message, language);
        
        // Save user message
        ChatMessage userMessage = new ChatMessage(conversation, message, ChatMessage.MessageType.USER);
        userMessage.setIntent(intent);
        messageRepository.save(userMessage);
        
        // Generate response
        String response = generateResponse(conversation, message, intent, language);
        
        // Save bot response
        ChatMessage botMessage = new ChatMessage(conversation, response, ChatMessage.MessageType.BOT);
        messageRepository.save(botMessage);
        
        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);
        
        return response;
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

    private String generateResponse(ChatConversation conversation, String message, String intent, String language) {
        switch (intent) {
            case "greeting":
                return getLocalizedResponse("greeting", language);
            
            case "ticket_inquiry":
                return handleTicketInquiry(conversation, message, language);
            
            case "booking_request":
                return handleBookingRequest(conversation, message, language);
            
            case "price_inquiry":
                return handlePriceInquiry(conversation, message, language);
            
            case "availability_check":
                return handleAvailabilityCheck(conversation, message, language);
            
            case "museum_info":
                return handleMuseumInfo(conversation, message, language);
            
            case "help":
                return getLocalizedResponse("help", language);
            
            case "goodbye":
                return getLocalizedResponse("goodbye", language);
            
            default:
                return getLocalizedResponse("default", language);
        }
    }

    private String handleTicketInquiry(ChatConversation conversation, String message, String language) {
        List<Ticket> availableTickets = ticketRepository.findAvailableTickets();
        
        StringBuilder response = new StringBuilder();
        response.append(getLocalizedResponse("available_tickets", language)).append("\n\n");
        
        for (Ticket ticket : availableTickets) {
            response.append("🎫 ").append(ticket.getName())
                   .append(" - $").append(ticket.getPrice())
                   .append(" (").append(ticket.getAvailableQuantity()).append(" available)\n");
        }
        
        response.append("\n").append(getLocalizedResponse("ticket_inquiry_help", language));
        
        return response.toString();
    }

    private String handleBookingRequest(ChatConversation conversation, String message, String language) {
        // Extract ticket type and quantity from message
        String ticketType = extractTicketType(message);
        Integer quantity = extractQuantity(message);
        
        if (ticketType == null) {
            return getLocalizedResponse("specify_ticket_type", language) + "\n\n" +
                   "Available types:\n" +
                   "• General Entry\n" +
                   "• Special Exhibition\n" +
                   "• Guided Tour\n" +
                   "• Workshop\n" +
                   "• Event";
        }
        
        if (quantity == null || quantity <= 0) {
            return getLocalizedResponse("specify_quantity", language);
        }
        
        // Store booking context
        conversation.setCurrentIntent("booking_in_progress");
        Map<String, Object> context = new HashMap<>();
        context.put("ticketType", ticketType);
        context.put("quantity", quantity);
        conversation.setContextData(context.toString());
        
        return String.format(getLocalizedResponse("booking_confirmation", language), quantity, ticketType) +
               "\n\nTo complete your booking, please visit our booking page: http://localhost:3000/booking";
    }

    private String handlePriceInquiry(ChatConversation conversation, String message, String language) {
        List<Ticket> tickets = ticketRepository.findAvailableTickets();
        
        StringBuilder response = new StringBuilder();
        response.append(getLocalizedResponse("price_list", language)).append("\n\n");
        
        for (Ticket ticket : tickets) {
            response.append("💰 ").append(ticket.getName())
                   .append(": $").append(ticket.getPrice()).append("\n");
        }
        
        return response.toString();
    }

    private String handleAvailabilityCheck(ChatConversation conversation, String message, String language) {
        LocalDateTime today = LocalDateTime.now();
        List<Ticket> availableTickets = ticketRepository.findAvailableTicketsForDate(today);
        
        StringBuilder response = new StringBuilder();
        response.append(getLocalizedResponse("availability_today", language)).append("\n\n");
        
        for (Ticket ticket : availableTickets) {
            response.append("✅ ").append(ticket.getName())
                   .append(": ").append(ticket.getAvailableQuantity())
                   .append(" tickets available\n");
        }
        
        return response.toString();
    }

    private String handleMuseumInfo(ChatConversation conversation, String message, String language) {
        StringBuilder response = new StringBuilder();
        
        // Extract city from message
        String city = extractCityFromMessage(message);
        
        List<Museum> museums;
        if (city != null && !city.isEmpty()) {
            museums = museumService.getMuseumsByCity(city);
            if (museums.isEmpty()) {
                museums = museumService.getAllMuseums();
                if (language.equals("es")) {
                    response.append("No encontré museos en ").append(city).append(". Aquí están todos los museos disponibles:\n\n");
                } else if (language.equals("fr")) {
                    response.append("Je n'ai pas trouvé de musées à ").append(city).append(". Voici tous les musées disponibles:\n\n");
                } else if (language.equals("hi")) {
                    response.append(city).append(" में कोई संग्रहालय नहीं मिला। यहां सभी उपलब्ध संग्रहालय हैं:\n\n");
                } else {
                    response.append("No museums found in ").append(city).append(". Here are all available museums:\n\n");
                }
            } else {
                if (language.equals("es")) {
                    response.append("🏛️ Museos en ").append(city).append(":\n\n");
                } else if (language.equals("fr")) {
                    response.append("🏛️ Musées à ").append(city).append(":\n\n");
                } else if (language.equals("hi")) {
                    response.append("🏛️ ").append(city).append(" में संग्रहालय:\n\n");
                } else {
                    response.append("🏛️ Museums in ").append(city).append(":\n\n");
                }
            }
        } else {
            museums = museumService.getAllMuseums();
            if (language.equals("es")) {
                response.append("🏛️ Museos Disponibles:\n\n");
            } else if (language.equals("fr")) {
                response.append("🏛️ Musées Disponibles:\n\n");
            } else if (language.equals("hi")) {
                response.append("🏛️ उपलब्ध संग्रहालय:\n\n");
            } else {
                response.append("🏛️ Available Museums:\n\n");
            }
        }
        
        // Limit to first 10 museums to avoid overwhelming response
        int count = Math.min(museums.size(), 10);
        for (int i = 0; i < count; i++) {
            Museum museum = museums.get(i);
            response.append((i + 1)).append(". ").append(museum.getName()).append("\n");
            response.append("   📍 ").append(museum.getCity()).append("\n");
            
            if (language.equals("es")) {
                response.append("   💰 Precio: Adulto ₹").append(museum.getAdultPrice())
                        .append(", Niño ₹").append(museum.getChildPrice()).append("\n");
                response.append("   🕒 Horario: ").append(museum.getOpenTime())
                        .append(" - ").append(museum.getCloseTime()).append("\n");
                response.append("   🚫 Cerrado: ").append(museum.getClosedDay()).append("\n");
            } else if (language.equals("fr")) {
                response.append("   💰 Prix: Adulte ₹").append(museum.getAdultPrice())
                        .append(", Enfant ₹").append(museum.getChildPrice()).append("\n");
                response.append("   🕒 Heures: ").append(museum.getOpenTime())
                        .append(" - ").append(museum.getCloseTime()).append("\n");
                response.append("   🚫 Fermé: ").append(museum.getClosedDay()).append("\n");
            } else if (language.equals("hi")) {
                response.append("   💰 कीमत: वयस्क ₹").append(museum.getAdultPrice())
                        .append(", बच्चा ₹").append(museum.getChildPrice()).append("\n");
                response.append("   🕒 समय: ").append(museum.getOpenTime())
                        .append(" - ").append(museum.getCloseTime()).append("\n");
                response.append("   🚫 बंद: ").append(museum.getClosedDay()).append("\n");
            } else {
                response.append("   💰 Price: Adult ₹").append(museum.getAdultPrice())
                        .append(", Child ₹").append(museum.getChildPrice()).append("\n");
                response.append("   🕒 Hours: ").append(museum.getOpenTime())
                        .append(" - ").append(museum.getCloseTime()).append("\n");
                response.append("   🚫 Closed: ").append(museum.getClosedDay()).append("\n");
            }
            
            if (museum.getContact() != null && !museum.getContact().isEmpty()) {
                response.append("   📞 ").append(museum.getContact()).append("\n");
            }
            
            response.append("\n");
        }
        
        if (museums.size() > 10) {
            if (language.equals("es")) {
                response.append("... y ").append(museums.size() - 10).append(" museos más disponibles.\n");
            } else if (language.equals("fr")) {
                response.append("... et ").append(museums.size() - 10).append(" musées de plus disponibles.\n");
            } else if (language.equals("hi")) {
                response.append("... और ").append(museums.size() - 10).append(" संग्रहालय उपलब्ध हैं।\n");
            } else {
                response.append("... and ").append(museums.size() - 10).append(" more museums available.\n");
            }
        }
        
        return response.toString();
    }
    
    private String extractCityFromMessage(String message) {
        message = message.toLowerCase();
        String[] cities = {"delhi", "mumbai", "kolkata", "chennai", "bangalore", "hyderabad", 
                          "pune", "jaipur", "ahmedabad", "surat", "lucknow", "bhopal", 
                          "patna", "thiruvananthapuram", "mysore", "vadodara", "indore", "bhubaneswar"};
        
        for (String city : cities) {
            if (message.contains(city)) {
                // Capitalize first letter
                return city.substring(0, 1).toUpperCase() + city.substring(1);
            }
        }
        
        return null;
    }

    private String extractTicketType(String message) {
        message = message.toLowerCase();
        if (message.contains("general") || message.contains("entry")) {
            return "GENERAL_ENTRY";
        } else if (message.contains("exhibition") || message.contains("special")) {
            return "SPECIAL_EXHIBITION";
        } else if (message.contains("tour") || message.contains("guided")) {
            return "GUIDED_TOUR";
        } else if (message.contains("workshop")) {
            return "WORKSHOP";
        } else if (message.contains("event")) {
            return "EVENT";
        }
        return null;
    }

    private Integer extractQuantity(String message) {
        Pattern pattern = Pattern.compile("\\b(\\d+)\\b");
        java.util.regex.Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return null;
    }

    private String getLocalizedResponse(String key, String language) {
        String responseKey = key + "_" + language;
        return responses.getOrDefault(responseKey, responses.get(key + "_en"));
    }

    private void initializeResponses() {
        // English responses
        responses.put("greeting_en", "Hello! Welcome to the National Science Museum. I can help you with ticket bookings, pricing, and general information. How can I assist you today?");
        responses.put("help_en", "I can help you with:\n• Ticket information and prices\n• Booking tickets\n• Checking availability\n• General museum information\n• Opening hours and location\n\nWhat would you like to know?");
        responses.put("available_tickets_en", "Here are our available tickets:");
        responses.put("ticket_inquiry_help_en", "Would you like to book any of these tickets? Just say 'book 2 general tickets' or similar!");
        responses.put("specify_ticket_type_en", "Please specify which type of ticket you'd like to book.");
        responses.put("specify_quantity_en", "Please specify how many tickets you need.");
        responses.put("booking_confirmation_en", "Great! You want to book %d %s ticket(s). Please visit our booking page to complete your purchase.");
        responses.put("price_list_en", "Here are our current ticket prices:");
        responses.put("availability_today_en", "Here's today's ticket availability:");
        responses.put("default_en", "I'm sorry, I didn't understand that. You can ask me about:\n• Ticket prices\n• Available tickets\n• Booking tickets\n• Museum information\n\nTry asking 'show me tickets' or 'what are the prices'");
        
        // Add more languages as needed
        // Spanish responses
        responses.put("greeting_es", "¡Hola! Bienvenido al Museo Nacional de Ciencias. Puedo ayudarte con reservas de boletos, precios e información general. ¿Cómo puedo asistirte hoy?");
        responses.put("help_es", "Puedo ayudarte con:\n• Información y precios de boletos\n• Reservar boletos\n• Verificar disponibilidad\n• Información general del museo\n• Horarios y ubicación\n\n¿Qué te gustaría saber?");
        responses.put("available_tickets_es", "Aquí están nuestros boletos disponibles:");
        responses.put("ticket_inquiry_help_es", "¿Te gustaría reservar alguno de estos boletos? ¡Solo di 'reservar 2 boletos generales' o similar!");
        responses.put("specify_ticket_type_es", "Por favor especifica qué tipo de boleto te gustaría reservar.");
        responses.put("specify_quantity_es", "Por favor especifica cuántos boletos necesitas.");
        responses.put("booking_confirmation_es", "¡Excelente! Quieres reservar %d boleto(s) de %s. Por favor visita nuestra página de reservas para completar tu compra.");
        responses.put("price_list_es", "Aquí están nuestros precios actuales de boletos:");
        responses.put("availability_today_es", "Aquí está la disponibilidad de boletos de hoy:");
        responses.put("default_es", "Lo siento, no entendí eso. Puedes preguntarme sobre:\n• Precios de boletos\n• Boletos disponibles\n• Reservar boletos\n• Información del museo\n\nIntenta preguntar 'muéstrame boletos' o '¿cuáles son los precios?'");
        
        // French responses
        responses.put("greeting_fr", "Bonjour! Bienvenue au Musée National des Sciences. Je peux vous aider avec les réservations de billets, les prix et les informations générales. Comment puis-je vous aider aujourd'hui?");
        responses.put("help_fr", "Je peux vous aider avec:\n• Informations et prix des billets\n• Réservation de billets\n• Vérification de disponibilité\n• Informations générales du musée\n• Horaires et emplacement\n\nQue souhaitez-vous savoir?");
        responses.put("available_tickets_fr", "Voici nos billets disponibles:");
        responses.put("ticket_inquiry_help_fr", "Souhaitez-vous réserver l'un de ces billets? Dites simplement 'réserver 2 billets généraux' ou similaire!");
        responses.put("specify_ticket_type_fr", "Veuillez spécifier quel type de billet vous souhaitez réserver.");
        responses.put("specify_quantity_fr", "Veuillez spécifier combien de billets vous avez besoin.");
        responses.put("booking_confirmation_fr", "Parfait! Vous voulez réserver %d billet(s) %s. Veuillez visiter notre page de réservation pour finaliser votre achat.");
        responses.put("price_list_fr", "Voici nos prix actuels des billets:");
        responses.put("availability_today_fr", "Voici la disponibilité des billets d'aujourd'hui:");
        responses.put("default_fr", "Désolé, je n'ai pas compris. Vous pouvez me demander:\n• Prix des billets\n• Billets disponibles\n• Réserver des billets\n• Informations du musée\n\nEssayez de demander 'montrez-moi les billets' ou 'quels sont les prix?'");
        
        // Hindi responses
        responses.put("greeting_hi", "नमस्ते! राष्ट्रीय विज्ञान संग्रहालय में आपका स्वागत है। मैं टिकट बुकिंग, मूल्य निर्धारण और सामान्य जानकारी में आपकी सहायता कर सकता हूं। आज मैं आपकी कैसे सहायता कर सकता हूं?");
        responses.put("help_hi", "मैं आपकी सहायता कर सकता हूं:\n• टिकट की जानकारी और कीमतें\n• टिकट बुकिंग\n• उपलब्धता जांचना\n• संग्रहालय की सामान्य जानकारी\n• खुलने का समय और स्थान\n\nआप क्या जानना चाहेंगे?");
        responses.put("available_tickets_hi", "यहाँ हमारे उपलब्ध टिकट हैं:");
        responses.put("ticket_inquiry_help_hi", "क्या आप इनमें से कोई टिकट बुक करना चाहेंगे? बस कहें '2 सामान्य टिकट बुक करें' या इसी तरह!");
        responses.put("specify_ticket_type_hi", "कृपया बताएं कि आप किस प्रकार का टिकट बुक करना चाहते हैं।");
        responses.put("specify_quantity_hi", "कृपया बताएं कि आपको कितने टिकट चाहिए।");
        responses.put("booking_confirmation_hi", "बहुत बढ़िया! आप %d %s टिकट बुक करना चाहते हैं। कृपया अपनी खरीदारी पूरी करने के लिए हमारे बुकिंग पेज पर जाएं।");
        responses.put("price_list_hi", "यहाँ हमारी वर्तमान टिकट कीमतें हैं:");
        responses.put("availability_today_hi", "यहाँ आज की टिकट उपलब्धता है:");
        responses.put("default_hi", "क्षमा करें, मैं समझ नहीं पाया। आप मुझसे पूछ सकते हैं:\n• टिकट की कीमतें\n• उपलब्ध टिकट\n• टिकट बुकिंग\n• संग्रहालय की जानकारी\n\n'टिकट दिखाएं' या 'कीमतें क्या हैं' पूछने की कोशिश करें");
        
        // Goodbye responses
        responses.put("goodbye_en", "Thank you for visiting the National Science Museum! Have a wonderful day and we look forward to seeing you soon! 🎉");
        responses.put("goodbye_es", "¡Gracias por visitar el Museo Nacional de Ciencias! ¡Que tengas un día maravilloso y esperamos verte pronto! 🎉");
        responses.put("goodbye_fr", "Merci d'avoir visité le Musée National des Sciences! Passez une merveilleuse journée et nous avons hâte de vous revoir bientôt! 🎉");
        responses.put("goodbye_hi", "राष्ट्रीय विज्ञान संग्रहालय में आने के लिए धन्यवाद! आपका दिन शुभ हो और हम जल्द ही आपसे मिलने की प्रतीक्षा कर रहे हैं! 🎉");
    }
}