package com.museum.ticketing.controller;

import com.museum.ticketing.entity.Booking;
import com.museum.ticketing.entity.User;
import com.museum.ticketing.service.BookingService;
import com.museum.ticketing.service.BookingService.BookingRequest;
import com.museum.ticketing.service.BookingService.PaymentRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:3002"}, allowCredentials = "true")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping
    public ResponseEntity<Booking> createBooking(@RequestBody CreateBookingRequest request) {
        try {
            // For demo purposes, create a temporary user
            // In real implementation, get user from authentication context
            User user = new User();
            user.setId(1L);
            user.setEmail(request.getCustomerEmail());
            user.setFullName(request.getCustomerName());
            
            Booking booking = bookingService.createBooking(
                user,
                request.getBookingRequests(),
                request.getVisitDate()
            );
            
            // Set customer details
            booking.setCustomerName(request.getCustomerName());
            booking.setCustomerEmail(request.getCustomerEmail());
            booking.setCustomerPhone(request.getCustomerPhone());
            
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{bookingId}/payment")
    public ResponseEntity<Booking> processPayment(
            @PathVariable Long bookingId,
            @RequestBody PaymentRequest paymentRequest) {
        try {
            Booking booking = bookingService.processPayment(bookingId, paymentRequest);
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/reference/{reference}")
    public ResponseEntity<Booking> getBookingByReference(@PathVariable String reference) {
        return bookingService.findByReference(reference)
            .map(booking -> ResponseEntity.ok(booking))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(@PathVariable Long id) {
        // Implementation would fetch booking by ID
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<Booking> cancelBooking(@PathVariable Long bookingId) {
        try {
            Booking booking = bookingService.cancelBooking(bookingId);
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    public static class CreateBookingRequest {
        private List<BookingRequest> bookingRequests;
        private LocalDateTime visitDate;
        private String customerName;
        private String customerEmail;
        private String customerPhone;
        
        public List<BookingRequest> getBookingRequests() { return bookingRequests; }
        public void setBookingRequests(List<BookingRequest> bookingRequests) { this.bookingRequests = bookingRequests; }
        
        public LocalDateTime getVisitDate() { return visitDate; }
        public void setVisitDate(LocalDateTime visitDate) { this.visitDate = visitDate; }
        
        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        
        public String getCustomerEmail() { return customerEmail; }
        public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
        
        public String getCustomerPhone() { return customerPhone; }
        public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    }
}