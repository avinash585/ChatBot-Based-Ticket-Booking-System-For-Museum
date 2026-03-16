package com.museum.ticketing.repository;

import com.museum.ticketing.entity.BookingItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookingItemRepository extends JpaRepository<BookingItem, Long> {
    
    @Query("SELECT t.name, SUM(bi.quantity), SUM(bi.totalPrice) " +
           "FROM BookingItem bi JOIN bi.ticket t JOIN bi.booking b " +
           "WHERE b.paymentStatus = 'COMPLETED' " +
           "GROUP BY t.id, t.name " +
           "ORDER BY SUM(bi.quantity) DESC")
    List<Object[]> findPopularTickets();
    
    @Query("SELECT bi FROM BookingItem bi JOIN bi.booking b WHERE b.id = :bookingId")
    List<BookingItem> findByBookingId(Long bookingId);
}