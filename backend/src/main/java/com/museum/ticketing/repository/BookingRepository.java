package com.museum.ticketing.repository;

import com.museum.ticketing.entity.Booking;
import com.museum.ticketing.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByBookingReference(String bookingReference);
    
    List<Booking> findByUserOrderByBookingDateDesc(User user);
    
    List<Booking> findByStatus(Booking.BookingStatus status);
    
    @Query("SELECT b FROM Booking b WHERE b.visitDate BETWEEN :startDate AND :endDate")
    List<Booking> findBookingsByVisitDateRange(@Param("startDate") LocalDateTime startDate, 
                                               @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = :status AND b.bookingDate >= :date")
    Long countBookingsByStatusAndDateAfter(@Param("status") Booking.BookingStatus status, 
                                          @Param("date") LocalDateTime date);
}