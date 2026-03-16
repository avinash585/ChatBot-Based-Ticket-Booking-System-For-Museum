package com.museum.ticketing.service;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class NLPService {

    private final Map<String, List<String>> intentPatterns = new HashMap<>();
    private final Map<String, List<String>> entityPatterns = new HashMap<>();

    public NLPService() {
        initializePatterns();
    }

    public String detectIntent(String message, String language) {
        message = message.toLowerCase().trim();
        
        // Check each intent pattern
        for (Map.Entry<String, List<String>> entry : intentPatterns.entrySet()) {
            String intent = entry.getKey();
            List<String> patterns = entry.getValue();
            
            for (String pattern : patterns) {
                if (message.contains(pattern.toLowerCase())) {
                    return intent;
                }
            }
        }
        
        return "unknown";
    }

    public Map<String, String> extractEntities(String message) {
        Map<String, String> entities = new HashMap<>();
        message = message.toLowerCase();
        
        // Extract numbers (quantity)
        Pattern numberPattern = Pattern.compile("\\b(\\d+)\\b");
        java.util.regex.Matcher numberMatcher = numberPattern.matcher(message);
        if (numberMatcher.find()) {
            entities.put("quantity", numberMatcher.group(1));
        }
        
        // Extract ticket types
        if (message.contains("general") || message.contains("entry")) {
            entities.put("ticket_type", "GENERAL_ENTRY");
        } else if (message.contains("exhibition") || message.contains("special")) {
            entities.put("ticket_type", "SPECIAL_EXHIBITION");
        } else if (message.contains("tour") || message.contains("guided")) {
            entities.put("ticket_type", "GUIDED_TOUR");
        } else if (message.contains("workshop")) {
            entities.put("ticket_type", "WORKSHOP");
        } else if (message.contains("event")) {
            entities.put("ticket_type", "EVENT");
        }
        
        // Extract dates (basic implementation)
        if (message.contains("today")) {
            entities.put("date", "today");
        } else if (message.contains("tomorrow")) {
            entities.put("date", "tomorrow");
        } else if (message.contains("weekend")) {
            entities.put("date", "weekend");
        }
        
        return entities;
    }

    public double calculateConfidence(String message, String intent) {
        message = message.toLowerCase();
        List<String> patterns = intentPatterns.get(intent);
        
        if (patterns == null) {
            return 0.0;
        }
        
        int matches = 0;
        for (String pattern : patterns) {
            if (message.contains(pattern.toLowerCase())) {
                matches++;
            }
        }
        
        return (double) matches / patterns.size();
    }

    private void initializePatterns() {
        // Greeting patterns
        intentPatterns.put("greeting", Arrays.asList(
            "hello", "hi", "hey", "good morning", "good afternoon", "good evening",
            "hola", "bonjour", "salut", "guten tag", "namaste", "namaskar"
        ));
        
        // Ticket inquiry patterns
        intentPatterns.put("ticket_inquiry", Arrays.asList(
            "ticket", "tickets", "what tickets", "available tickets", "ticket types", "show tickets",
            "boleto", "boletos", "billet", "billets", "eintrittskarte", "टिकट"
        ));
        
        // Booking request patterns
        intentPatterns.put("booking_request", Arrays.asList(
            "book", "reserve", "buy", "purchase", "i want", "i need", "get me",
            "reservar", "comprar", "réserver", "acheter", "buchen", "kaufen", "बुक करें"
        ));
        
        // Price inquiry patterns
        intentPatterns.put("price_inquiry", Arrays.asList(
            "price", "cost", "how much", "pricing", "fee", "rates",
            "precio", "costo", "prix", "coût", "preis", "kosten", "कीमत", "दाम"
        ));
        
        // Availability check patterns
        intentPatterns.put("availability_check", Arrays.asList(
            "available", "availability", "open", "when", "schedule", "today",
            "disponible", "disponibilidad", "disponible", "disponibilité", "verfügbar", "उपलब्ध"
        ));
        
        // Museum information patterns
        intentPatterns.put("museum_info", Arrays.asList(
            "museum", "location", "address", "hours", "phone", "contact", "information", "about",
            "museo", "ubicación", "dirección", "horarios", "teléfono", "información",
            "musée", "emplacement", "adresse", "heures", "téléphone", "informations",
            "संग्रहालय", "स्थान", "पता", "समय", "फोन", "जानकारी"
        ));
        
        // Help patterns
        intentPatterns.put("help", Arrays.asList(
            "help", "assist", "support", "what can you do", "options", "commands",
            "ayuda", "asistir", "aide", "aider", "hilfe", "helfen", "सहायता", "मदद"
        ));
        
        // Goodbye patterns
        intentPatterns.put("goodbye", Arrays.asList(
            "bye", "goodbye", "see you", "thanks", "thank you", "exit", "quit",
            "adiós", "gracias", "au revoir", "merci", "auf wiedersehen", "danke",
            "अलविदा", "धन्यवाद", "नमस्ते"
        ));
    }
}