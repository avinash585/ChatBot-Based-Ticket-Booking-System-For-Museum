package com.museum.ticketing.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "museums")
public class Museum {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String city;
    private String openTime;
    private String closeTime;
    private String closedDay;
    private Integer adultPrice;
    private Integer childPrice;
    
    @ElementCollection
    @CollectionTable(name = "museum_shows", joinColumns = @JoinColumn(name = "museum_id"))
    @Column(name = "show_name")
    private List<String> shows;
    
    @ElementCollection
    @CollectionTable(name = "museum_facilities", joinColumns = @JoinColumn(name = "museum_id"))
    @Column(name = "facility_name")
    private List<String> facilities;
    
    private String contact;

    // Constructors
    public Museum() {}

    public Museum(String name, String city, String openTime, String closeTime, String closedDay,
                  Integer adultPrice, Integer childPrice, List<String> shows, 
                  List<String> facilities, String contact) {
        this.name = name;
        this.city = city;
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.closedDay = closedDay;
        this.adultPrice = adultPrice;
        this.childPrice = childPrice;
        this.shows = shows;
        this.facilities = facilities;
        this.contact = contact;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getOpenTime() { return openTime; }
    public void setOpenTime(String openTime) { this.openTime = openTime; }

    public String getCloseTime() { return closeTime; }
    public void setCloseTime(String closeTime) { this.closeTime = closeTime; }

    public String getClosedDay() { return closedDay; }
    public void setClosedDay(String closedDay) { this.closedDay = closedDay; }

    public Integer getAdultPrice() { return adultPrice; }
    public void setAdultPrice(Integer adultPrice) { this.adultPrice = adultPrice; }

    public Integer getChildPrice() { return childPrice; }
    public void setChildPrice(Integer childPrice) { this.childPrice = childPrice; }

    public List<String> getShows() { return shows; }
    public void setShows(List<String> shows) { this.shows = shows; }

    public List<String> getFacilities() { return facilities; }
    public void setFacilities(List<String> facilities) { this.facilities = facilities; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
}