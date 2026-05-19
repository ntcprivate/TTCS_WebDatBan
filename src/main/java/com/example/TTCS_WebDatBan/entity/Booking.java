package com.example.TTCS_WebDatBan.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "bookings")
@Getter
@Setter
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;
    private String customerPhone;
    private String customerEmail;

    private LocalDate bookingDate;
    private LocalTime bookingTime;

    private Integer numberOfPeople;
    private Integer totalAmount;
    private Boolean reviewed = false;
    @Column(length = 1000)
    private String note;

    private LocalDateTime createdAt;

    private String status = "Chờ xác nhận";

    @ManyToOne
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;
    @OneToMany(mappedBy = "booking")
    private List<BookingItem> items;
}