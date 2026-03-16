package com.museum.ticketing.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "tickets")
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    private String description;

    @NotNull
    @Positive
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private TicketType type;

    @NotNull
    private Integer availableQuantity;

    private Integer maxQuantityPerBooking = 10;

    private LocalDateTime validFrom;
    private LocalDateTime validUntil;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    private Boolean active = true;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<BookingItem> bookingItems;

    // Constructors
    public Ticket() {}

    public Ticket(String name, String description, BigDecimal price, TicketType type, Integer availableQuantity) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.type = type;
        this.availableQuantity = availableQuantity;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public TicketType getType() { return type; }
    public void setType(TicketType type) { this.type = type; }

    public Integer getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; }

    public Integer getMaxQuantityPerBooking() { return maxQuantityPerBooking; }
    public void setMaxQuantityPerBooking(Integer maxQuantityPerBooking) { this.maxQuantityPerBooking = maxQuantityPerBooking; }

    public LocalDateTime getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDateTime validFrom) { this.validFrom = validFrom; }

    public LocalDateTime getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDateTime validUntil) { this.validUntil = validUntil; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public List<BookingItem> getBookingItems() { return bookingItems; }
    public void setBookingItems(List<BookingItem> bookingItems) { this.bookingItems = bookingItems; }

    public enum TicketType {
        GENERAL_ENTRY, SPECIAL_EXHIBITION, GUIDED_TOUR, WORKSHOP, EVENT
    }
}