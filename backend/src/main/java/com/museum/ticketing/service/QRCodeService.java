package com.museum.ticketing.service;

import com.museum.ticketing.entity.Booking;
import org.springframework.stereotype.Service;
import java.util.Base64;

@Service
public class QRCodeService {

    public String generateBookingQRCode(Booking booking) {
        // Generate QR code data
        String qrData = String.format(
            "BOOKING:%s|NAME:%s|DATE:%s|AMOUNT:$%.2f",
            booking.getBookingReference(),
            booking.getCustomerName(),
            booking.getVisitDate(),
            booking.getTotalAmount()
        );
        
        // For now, return a data URL that can be used with a QR code library on frontend
        // In production, you would use a library like ZXing to generate actual QR code image
        return Base64.getEncoder().encodeToString(qrData.getBytes());
    }

    public String generateTicketQRCode(String ticketId, String bookingReference) {
        String qrData = String.format("TICKET:%s|BOOKING:%s", ticketId, bookingReference);
        return Base64.getEncoder().encodeToString(qrData.getBytes());
    }
}
