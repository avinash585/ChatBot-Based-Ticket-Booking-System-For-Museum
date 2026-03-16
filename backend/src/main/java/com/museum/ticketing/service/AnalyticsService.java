package com.museum.ticketing.service;

import com.museum.ticketing.entity.Booking;
import com.museum.ticketing.entity.Ticket;
import com.museum.ticketing.repository.BookingRepository;
import com.museum.ticketing.repository.TicketRepository;
import com.museum.ticketing.repository.BookingItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private BookingItemRepository bookingItemRepository;

    public AnalyticsDashboard getDashboardData() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).truncatedTo(ChronoUnit.DAYS);
        LocalDateTime startOfWeek = now.minusDays(now.getDayOfWeek().getValue() - 1).truncatedTo(ChronoUnit.DAYS);
        LocalDateTime startOfDay = now.truncatedTo(ChronoUnit.DAYS);

        AnalyticsDashboard dashboard = new AnalyticsDashboard();
        
        // Revenue metrics
        dashboard.setTotalRevenue(calculateTotalRevenue());
        dashboard.setMonthlyRevenue(calculateRevenueForPeriod(startOfMonth, now));
        dashboard.setWeeklyRevenue(calculateRevenueForPeriod(startOfWeek, now));
        dashboard.setDailyRevenue(calculateRevenueForPeriod(startOfDay, now));
        
        // Booking metrics
        dashboard.setTotalBookings(getTotalBookings());
        dashboard.setMonthlyBookings(getBookingsForPeriod(startOfMonth, now));
        dashboard.setWeeklyBookings(getBookingsForPeriod(startOfWeek, now));
        dashboard.setDailyBookings(getBookingsForPeriod(startOfDay, now));
        
        // Popular tickets
        dashboard.setPopularTickets(getPopularTickets());
        
        // Revenue trends (last 7 days)
        dashboard.setRevenueTrend(getRevenueTrend(7));
        
        // Booking status distribution
        dashboard.setBookingStatusDistribution(getBookingStatusDistribution());
        
        // Ticket type performance
        dashboard.setTicketTypePerformance(getTicketTypePerformance());
        
        return dashboard;
    }

    private BigDecimal calculateTotalRevenue() {
        return bookingRepository.findAll().stream()
            .filter(booking -> booking.getPaymentStatus() == Booking.PaymentStatus.COMPLETED)
            .map(Booking::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateRevenueForPeriod(LocalDateTime start, LocalDateTime end) {
        return bookingRepository.findBookingsByVisitDateRange(start, end).stream()
            .filter(booking -> booking.getPaymentStatus() == Booking.PaymentStatus.COMPLETED)
            .map(Booking::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Long getTotalBookings() {
        return bookingRepository.count();
    }

    private Long getBookingsForPeriod(LocalDateTime start, LocalDateTime end) {
        return (long) bookingRepository.findBookingsByVisitDateRange(start, end).size();
    }

    private List<PopularTicket> getPopularTickets() {
        return bookingItemRepository.findPopularTickets().stream()
            .limit(5)
            .map(result -> new PopularTicket(
                (String) result[0], // ticket name
                ((Number) result[1]).longValue(), // total sold
                (BigDecimal) result[2] // total revenue
            ))
            .collect(Collectors.toList());
    }

    private List<RevenuePoint> getRevenueTrend(int days) {
        List<RevenuePoint> trend = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime date = now.minusDays(i).truncatedTo(ChronoUnit.DAYS);
            LocalDateTime nextDate = date.plusDays(1);
            
            BigDecimal revenue = calculateRevenueForPeriod(date, nextDate);
            trend.add(new RevenuePoint(date, revenue));
        }
        
        return trend;
    }

    private Map<String, Long> getBookingStatusDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        
        for (Booking.BookingStatus status : Booking.BookingStatus.values()) {
            Long count = bookingRepository.countBookingsByStatusAndDateAfter(
                status, LocalDateTime.now().minusMonths(1)
            );
            distribution.put(status.name(), count);
        }
        
        return distribution;
    }

    private List<TicketTypePerformance> getTicketTypePerformance() {
        return Arrays.stream(Ticket.TicketType.values())
            .map(type -> {
                List<Ticket> tickets = ticketRepository.findByTypeAndActiveTrue(type);
                long totalSold = tickets.stream()
                    .mapToLong(ticket -> ticket.getBookingItems().stream()
                        .mapToInt(item -> item.getQuantity())
                        .sum())
                    .sum();
                
                BigDecimal totalRevenue = tickets.stream()
                    .flatMap(ticket -> ticket.getBookingItems().stream())
                    .map(item -> item.getTotalPrice())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                return new TicketTypePerformance(type.name(), totalSold, totalRevenue);
            })
            .collect(Collectors.toList());
    }

    // Data classes
    public static class AnalyticsDashboard {
        private BigDecimal totalRevenue;
        private BigDecimal monthlyRevenue;
        private BigDecimal weeklyRevenue;
        private BigDecimal dailyRevenue;
        
        private Long totalBookings;
        private Long monthlyBookings;
        private Long weeklyBookings;
        private Long dailyBookings;
        
        private List<PopularTicket> popularTickets;
        private List<RevenuePoint> revenueTrend;
        private Map<String, Long> bookingStatusDistribution;
        private List<TicketTypePerformance> ticketTypePerformance;
        
        // Getters and setters
        public BigDecimal getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
        
        public BigDecimal getMonthlyRevenue() { return monthlyRevenue; }
        public void setMonthlyRevenue(BigDecimal monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }
        
        public BigDecimal getWeeklyRevenue() { return weeklyRevenue; }
        public void setWeeklyRevenue(BigDecimal weeklyRevenue) { this.weeklyRevenue = weeklyRevenue; }
        
        public BigDecimal getDailyRevenue() { return dailyRevenue; }
        public void setDailyRevenue(BigDecimal dailyRevenue) { this.dailyRevenue = dailyRevenue; }
        
        public Long getTotalBookings() { return totalBookings; }
        public void setTotalBookings(Long totalBookings) { this.totalBookings = totalBookings; }
        
        public Long getMonthlyBookings() { return monthlyBookings; }
        public void setMonthlyBookings(Long monthlyBookings) { this.monthlyBookings = monthlyBookings; }
        
        public Long getWeeklyBookings() { return weeklyBookings; }
        public void setWeeklyBookings(Long weeklyBookings) { this.weeklyBookings = weeklyBookings; }
        
        public Long getDailyBookings() { return dailyBookings; }
        public void setDailyBookings(Long dailyBookings) { this.dailyBookings = dailyBookings; }
        
        public List<PopularTicket> getPopularTickets() { return popularTickets; }
        public void setPopularTickets(List<PopularTicket> popularTickets) { this.popularTickets = popularTickets; }
        
        public List<RevenuePoint> getRevenueTrend() { return revenueTrend; }
        public void setRevenueTrend(List<RevenuePoint> revenueTrend) { this.revenueTrend = revenueTrend; }
        
        public Map<String, Long> getBookingStatusDistribution() { return bookingStatusDistribution; }
        public void setBookingStatusDistribution(Map<String, Long> bookingStatusDistribution) { this.bookingStatusDistribution = bookingStatusDistribution; }
        
        public List<TicketTypePerformance> getTicketTypePerformance() { return ticketTypePerformance; }
        public void setTicketTypePerformance(List<TicketTypePerformance> ticketTypePerformance) { this.ticketTypePerformance = ticketTypePerformance; }
    }

    public static class PopularTicket {
        private String name;
        private Long totalSold;
        private BigDecimal totalRevenue;
        
        public PopularTicket(String name, Long totalSold, BigDecimal totalRevenue) {
            this.name = name;
            this.totalSold = totalSold;
            this.totalRevenue = totalRevenue;
        }
        
        public String getName() { return name; }
        public Long getTotalSold() { return totalSold; }
        public BigDecimal getTotalRevenue() { return totalRevenue; }
    }

    public static class RevenuePoint {
        private LocalDateTime date;
        private BigDecimal revenue;
        
        public RevenuePoint(LocalDateTime date, BigDecimal revenue) {
            this.date = date;
            this.revenue = revenue;
        }
        
        public LocalDateTime getDate() { return date; }
        public BigDecimal getRevenue() { return revenue; }
    }

    public static class TicketTypePerformance {
        private String type;
        private Long totalSold;
        private BigDecimal totalRevenue;
        
        public TicketTypePerformance(String type, Long totalSold, BigDecimal totalRevenue) {
            this.type = type;
            this.totalSold = totalSold;
            this.totalRevenue = totalRevenue;
        }
        
        public String getType() { return type; }
        public Long getTotalSold() { return totalSold; }
        public BigDecimal getTotalRevenue() { return totalRevenue; }
    }
}