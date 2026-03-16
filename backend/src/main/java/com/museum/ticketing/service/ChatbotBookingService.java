package com.museum.ticketing.service;

import com.museum.ticketing.entity.*;
import com.museum.ticketing.repository.*;
import com.museum.ticketing.service.BookingService.BookingRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Transactional
public class ChatbotBookingService {

    @Autowired
    private BookingService bookingService;
    
    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private ChatConversationRepository conversationRepository;
    
    @Autowired
    private QRCodeService qrCodeService;

    // Booking state management
    private static class BookingState {
        String step; // collect_tickets, collect_name, collect_email, collect_phone, collect_date, confirm
        Map<Long, Integer> selectedTickets = new HashMap<>();
        String customerName;
        String customerEmail;
        String customerPhone;
        LocalDateTime visitDate;
        
        public BookingState() {
            this.step = "collect_tickets";
        }
    }
    
    private Map<String, BookingState> sessionStates = new HashMap<>();

    public Map<String, Object> processBookingMessage(String sessionId, String message, String language) {
        BookingState state = sessionStates.computeIfAbsent(sessionId, k -> new BookingState());
        Map<String, Object> response = new HashMap<>();
        
        switch (state.step) {
            case "collect_tickets":
                return handleTicketSelection(sessionId, state, message, language);
                
            case "collect_name":
                return handleNameCollection(sessionId, state, message, language);
                
            case "collect_email":
                return handleEmailCollection(sessionId, state, message, language);
                
            case "collect_phone":
                return handlePhoneCollection(sessionId, state, message, language);
                
            case "collect_date":
                return handleDateCollection(sessionId, state, message, language);
                
            case "confirm":
                return handleConfirmation(sessionId, state, message, language);
                
            default:
                response.put("message", "Let's start your booking! Which tickets would you like?");
                response.put("needsInput", true);
                return response;
        }
    }

    private Map<String, Object> handleTicketSelection(String sessionId, BookingState state, String message, String language) {
        Map<String, Object> response = new HashMap<>();
        
        if (message.toLowerCase().contains("done") || message.toLowerCase().contains("finish") || 
            message.toLowerCase().contains("complete") || message.toLowerCase().contains("next")) {
            
            if (state.selectedTickets.isEmpty()) {
                response.put("message", "You haven't selected any tickets yet. Please select at least one ticket.");
                response.put("needsInput", true);
                response.put("showTickets", true);
                return response;
            }
            
            // Move to next step
            state.step = "collect_name";
            response.put("message", "Great! Now, what's your full name?");
            response.put("needsInput", true);
            return response;
        }
        
        // Try to extract ticket selection
        List<Ticket> allTickets = ticketRepository.findAvailableTickets();
        boolean ticketAdded = false;
        
        for (Ticket ticket : allTickets) {
            if (message.toLowerCase().contains(ticket.getName().toLowerCase()) || 
                message.toLowerCase().contains(ticket.getType().toString().toLowerCase().replace("_", " "))) {
                
                Integer quantity = extractQuantity(message);
                if (quantity == null || quantity <= 0) {
                    quantity = 1; // Default to 1 if not specified
                }
                
                if (quantity > ticket.getAvailableQuantity()) {
                    response.put("message", String.format("Sorry, only %d %s tickets are available. Please select a different quantity.", 
                        ticket.getAvailableQuantity(), ticket.getName()));
                    response.put("needsInput", true);
                    return response;
                }
                
                state.selectedTickets.put(ticket.getId(), quantity);
                ticketAdded = true;
                break;
            }
        }
        
        if (ticketAdded) {
            StringBuilder msg = new StringBuilder("✅ Ticket added!\n\n");
            msg.append("Your current selection:\n");
            double total = 0;
            
            for (Map.Entry<Long, Integer> entry : state.selectedTickets.entrySet()) {
                Ticket ticket = ticketRepository.findById(entry.getKey()).orElse(null);
                if (ticket != null) {
                    double itemTotal = ticket.getPrice().doubleValue() * entry.getValue();
                    msg.append(String.format("• %s x%d = $%.2f\n", ticket.getName(), entry.getValue(), itemTotal));
                    total += itemTotal;
                }
            }
            
            msg.append(String.format("\nTotal: $%.2f\n\n", total));
            msg.append("Would you like to add more tickets? Say 'done' when you're ready to continue.");
            
            response.put("message", msg.toString());
            response.put("needsInput", true);
            response.put("showTickets", true);
        } else {
            response.put("message", "I couldn't find that ticket. Here are the available tickets:");
            response.put("needsInput", true);
            response.put("showTickets", true);
        }
        
        return response;
    }

    private Map<String, Object> handleNameCollection(String sessionId, BookingState state, String message, String language) {
        Map<String, Object> response = new HashMap<>();
        
        if (message.trim().length() < 2) {
            response.put("message", "Please enter a valid name (at least 2 characters).");
            response.put("needsInput", true);
            return response;
        }
        
        state.customerName = message.trim();
        state.step = "collect_email";
        
        response.put("message", String.format("Thank you, %s! What's your email address?", state.customerName));
        response.put("needsInput", true);
        return response;
    }

    private Map<String, Object> handleEmailCollection(String sessionId, BookingState state, String message, String language) {
        Map<String, Object> response = new HashMap<>();
        
        if (!isValidEmail(message.trim())) {
            response.put("message", "Please enter a valid email address (e.g., example@email.com).");
            response.put("needsInput", true);
            return response;
        }
        
        state.customerEmail = message.trim();
        state.step = "collect_phone";
        
        response.put("message", "Great! What's your phone number?");
        response.put("needsInput", true);
        return response;
    }

    private Map<String, Object> handlePhoneCollection(String sessionId, BookingState state, String message, String language) {
        Map<String, Object> response = new HashMap<>();
        
        String phone = message.trim().replaceAll("[^0-9+]", "");
        if (phone.length() < 10) {
            response.put("message", "Please enter a valid phone number (at least 10 digits).");
            response.put("needsInput", true);
            return response;
        }
        
        state.customerPhone = phone;
        state.step = "collect_date";
        
        response.put("message", "When would you like to visit? (Please enter date in format: YYYY-MM-DD, e.g., 2024-12-25)");
        response.put("needsInput", true);
        return response;
    }

    private Map<String, Object> handleDateCollection(String sessionId, BookingState state, String message, String language) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            LocalDateTime visitDate = parseDate(message.trim());
            
            if (visitDate.isBefore(LocalDateTime.now())) {
                response.put("message", "Please enter a future date. When would you like to visit?");
                response.put("needsInput", true);
                return response;
            }
            
            state.visitDate = visitDate;
            state.step = "confirm";
            
            // Show booking summary
            StringBuilder summary = new StringBuilder("📋 Booking Summary:\n\n");
            summary.append(String.format("👤 Name: %s\n", state.customerName));
            summary.append(String.format("📧 Email: %s\n", state.customerEmail));
            summary.append(String.format("📱 Phone: %s\n", state.customerPhone));
            summary.append(String.format("📅 Visit Date: %s\n\n", visitDate.format(DateTimeFormatter.ofPattern("MMMM dd, yyyy"))));
            
            summary.append("🎫 Tickets:\n");
            double total = 0;
            
            for (Map.Entry<Long, Integer> entry : state.selectedTickets.entrySet()) {
                Ticket ticket = ticketRepository.findById(entry.getKey()).orElse(null);
                if (ticket != null) {
                    double itemTotal = ticket.getPrice().doubleValue() * entry.getValue();
                    summary.append(String.format("• %s x%d = $%.2f\n", ticket.getName(), entry.getValue(), itemTotal));
                    total += itemTotal;
                }
            }
            
            summary.append(String.format("\n💰 Total Amount: $%.2f\n\n", total));
            summary.append("Type 'confirm' to complete your booking or 'cancel' to start over.");
            
            response.put("message", summary.toString());
            response.put("needsInput", true);
            
        } catch (DateTimeParseException e) {
            response.put("message", "Invalid date format. Please enter date as YYYY-MM-DD (e.g., 2024-12-25)");
            response.put("needsInput", true);
        }
        
        return response;
    }

    private Map<String, Object> handleConfirmation(String sessionId, BookingState state, String message, String language) {
        Map<String, Object> response = new HashMap<>();
        
        if (message.toLowerCase().contains("cancel")) {
            sessionStates.remove(sessionId);
            response.put("message", "Booking cancelled. Type 'book tickets' to start a new booking.");
            response.put("needsInput", false);
            return response;
        }
        
        if (message.toLowerCase().contains("confirm")) {
            try {
                // Create booking
                User user = new User();
                user.setId(1L);
                user.setEmail(state.customerEmail);
                user.setFullName(state.customerName);
                
                List<BookingRequest> bookingRequests = new ArrayList<>();
                for (Map.Entry<Long, Integer> entry : state.selectedTickets.entrySet()) {
                    bookingRequests.add(new BookingRequest(entry.getKey(), entry.getValue()));
                }
                
                Booking booking = bookingService.createBooking(user, bookingRequests, state.visitDate);
                booking.setCustomerName(state.customerName);
                booking.setCustomerEmail(state.customerEmail);
                booking.setCustomerPhone(state.customerPhone);
                
                // Generate QR code
                String qrCodeData = qrCodeService.generateBookingQRCode(booking);
                
                // Build success response
                Map<String, Object> bookingData = new HashMap<>();
                bookingData.put("bookingReference", booking.getBookingReference());
                bookingData.put("totalAmount", booking.getTotalAmount());
                bookingData.put("visitDate", booking.getVisitDate());
                bookingData.put("customerName", booking.getCustomerName());
                bookingData.put("customerEmail", booking.getCustomerEmail());
                bookingData.put("qrCode", qrCodeData);
                
                List<Map<String, Object>> items = new ArrayList<>();
                for (BookingItem item : booking.getBookingItems()) {
                    Map<String, Object> itemData = new HashMap<>();
                    itemData.put("ticketName", item.getTicket().getName());
                    itemData.put("quantity", item.getQuantity());
                    itemData.put("price", item.getTotalPrice());
                    items.add(itemData);
                }
                bookingData.put("items", items);
                
                response.put("bookingData", bookingData);
                response.put("message", String.format(
                    "🎉 Booking Confirmed!\n\n" +
                    "Booking Reference: %s\n" +
                    "Total Amount: $%.2f\n\n" +
                    "A confirmation email has been sent to %s\n\n" +
                    "Please scan the QR code below at the museum entrance.",
                    booking.getBookingReference(),
                    booking.getTotalAmount(),
                    state.customerEmail
                ));
                response.put("needsInput", false);
                response.put("bookingComplete", true);
                
                // Clear session state
                sessionStates.remove(sessionId);
                
            } catch (Exception e) {
                response.put("message", "Sorry, there was an error processing your booking: " + e.getMessage() + "\nPlease try again.");
                response.put("needsInput", false);
                sessionStates.remove(sessionId);
            }
        } else {
            response.put("message", "Please type 'confirm' to complete your booking or 'cancel' to start over.");
            response.put("needsInput", true);
        }
        
        return response;
    }

    public Map<String, Object> startBooking(String sessionId, String language) {
        BookingState state = new BookingState();
        sessionStates.put(sessionId, state);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "🎫 Let's book your tickets!\n\nPlease select the tickets you want. You can say things like:\n• '2 adult tickets'\n• 'one child ticket'\n• 'general entry'\n\nSay 'done' when you're finished selecting.");
        response.put("needsInput", true);
        response.put("showTickets", true);
        response.put("bookingStarted", true);
        
        return response;
    }

    public void cancelBooking(String sessionId) {
        sessionStates.remove(sessionId);
    }

    public boolean isBookingInProgress(String sessionId) {
        return sessionStates.containsKey(sessionId);
    }

    private Integer extractQuantity(String message) {
        Pattern pattern = Pattern.compile("\\b(\\d+)\\b");
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        
        // Check for word numbers
        String lower = message.toLowerCase();
        if (lower.contains("one") || lower.contains("a ") || lower.contains("an ")) return 1;
        if (lower.contains("two")) return 2;
        if (lower.contains("three")) return 3;
        if (lower.contains("four")) return 4;
        if (lower.contains("five")) return 5;
        
        return null;
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    private LocalDateTime parseDate(String dateStr) throws DateTimeParseException {
        // Try different date formats
        String[] formats = {
            "yyyy-MM-dd",
            "dd-MM-yyyy",
            "MM-dd-yyyy",
            "yyyy/MM/dd",
            "dd/MM/yyyy",
            "MM/dd/yyyy"
        };
        
        for (String format : formats) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
                return LocalDateTime.parse(dateStr + " 00:00:00", 
                    DateTimeFormatter.ofPattern(format + " HH:mm:ss"));
            } catch (DateTimeParseException e) {
                // Try next format
            }
        }
        
        throw new DateTimeParseException("Unable to parse date", dateStr, 0);
    }
}
