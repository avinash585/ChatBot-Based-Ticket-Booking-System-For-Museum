package com.museum.ticketing.repository;

import com.museum.ticketing.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByActiveTrue();
    
    List<Ticket> findByTypeAndActiveTrue(Ticket.TicketType type);
    
    @Query("SELECT t FROM Ticket t WHERE t.active = true AND " +
           "(t.validFrom IS NULL OR t.validFrom <= :date) AND " +
           "(t.validUntil IS NULL OR t.validUntil >= :date)")
    List<Ticket> findAvailableTicketsForDate(LocalDateTime date);
    
    @Query("SELECT t FROM Ticket t WHERE t.active = true AND t.availableQuantity > 0")
    List<Ticket> findAvailableTickets();
}