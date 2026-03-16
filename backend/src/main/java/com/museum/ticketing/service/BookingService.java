package com.museum.ticketing.service;

import com.museum.ticketing.entity.*;
import com.museum.ticketing.repository.*;
import com.museum.ticketing.service.PaymentService.PaymentResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private PaymentService paymentService;

    public Booking createBooking(User user, List<BookingRequest> bookingRequests, LocalDateTime visitDate) {
        // Validate availability
        for (BookingRequest request : bookingRequests) {
            Ticket ticket = ticketRepository.findById(request.getTicketId())
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
            
            if (ticket.getAvailableQuantity() < request.getQuantity()) {
                throw new RuntimeException("Insufficient tickets available for " + ticket.getName());
            }
        }
        
        // Create booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setVisitDate(visitDate);
        booking.setBookingItems(new ArrayList<>());
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        // Create booking items
        for (BookingRequest request : bookingRequests) {
            Ticket ticket = ticketRepository.findById(request.getTicketId()).get();
            
            BookingItem item = new BookingItem(booking, ticket, request.getQuantity(), ticket.getPrice());
            booking.getBookingItems().add(item);
            
            totalAmount = totalAmount.add(item.getTotalPrice());
            
            // Update ticket availability
            ticket.setAvailableQuantity(ticket.getAvailableQuantity() - request.getQuantity());
            ticketRepository.save(ticket);
        }
        
        booking.setTotalAmount(totalAmount);
        
        return bookingRepository.save(booking);
    }

    public Booking processPayment(Long bookingId, PaymentRequest paymentRequest) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (booking.getPaymentStatus() == Booking.PaymentStatus.COMPLETED) {
            throw new RuntimeException("Payment already completed");
        }
        
        // Process payment
        PaymentResult paymentResult = paymentService.processPayment(paymentRequest, booking.getTotalAmount());
        
        if (paymentResult.isSuccess()) {
            booking.setPaymentStatus(Booking.PaymentStatus.COMPLETED);
            booking.setStatus(Booking.BookingStatus.CONFIRMED);
            booking.setPaymentTransactionId(paymentResult.getTransactionId());
        } else {
            booking.setPaymentStatus(Booking.PaymentStatus.FAILED);
            // Restore ticket availability
            restoreTicketAvailability(booking);
        }
        
        return bookingRepository.save(booking);
    }

    public Optional<Booking> findByReference(String bookingReference) {
        return bookingRepository.findByBookingReference(bookingReference);
    }

    public List<Booking> getUserBookings(User user) {
        return bookingRepository.findByUserOrderByBookingDateDesc(user);
    }

    public Booking cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking already cancelled");
        }
        
        if (booking.getStatus() == Booking.BookingStatus.COMPLETED) {
            throw new RuntimeException("Cannot cancel completed booking");
        }
        
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        
        // Restore ticket availability
        restoreTicketAvailability(booking);
        
        // Process refund if payment was completed
        if (booking.getPaymentStatus() == Booking.PaymentStatus.COMPLETED) {
            paymentService.processRefund(booking.getPaymentTransactionId(), booking.getTotalAmount());
            booking.setPaymentStatus(Booking.PaymentStatus.REFUNDED);
        }
        
        return bookingRepository.save(booking);
    }

    private void restoreTicketAvailability(Booking booking) {
        for (BookingItem item : booking.getBookingItems()) {
            Ticket ticket = item.getTicket();
            ticket.setAvailableQuantity(ticket.getAvailableQuantity() + item.getQuantity());
            ticketRepository.save(ticket);
        }
    }

    public static class BookingRequest {
        private Long ticketId;
        private Integer quantity;
        
        public BookingRequest() {}
        
        public BookingRequest(Long ticketId, Integer quantity) {
            this.ticketId = ticketId;
            this.quantity = quantity;
        }
        
        public Long getTicketId() { return ticketId; }
        public void setTicketId(Long ticketId) { this.ticketId = ticketId; }
        
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }

    public static class PaymentRequest {
        private String cardNumber;
        private String expiryMonth;
        private String expiryYear;
        private String cvv;
        private String cardHolderName;
        
        // Getters and setters
        public String getCardNumber() { return cardNumber; }
        public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
        
        public String getExpiryMonth() { return expiryMonth; }
        public void setExpiryMonth(String expiryMonth) { this.expiryMonth = expiryMonth; }
        
        public String getExpiryYear() { return expiryYear; }
        public void setExpiryYear(String expiryYear) { this.expiryYear = expiryYear; }
        
        public String getCvv() { return cvv; }
        public void setCvv(String cvv) { this.cvv = cvv; }
        
        public String getCardHolderName() { return cardHolderName; }
        public void setCardHolderName(String cardHolderName) { this.cardHolderName = cardHolderName; }
    }
}