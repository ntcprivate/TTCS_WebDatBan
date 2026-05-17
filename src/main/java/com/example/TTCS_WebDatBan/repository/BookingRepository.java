package com.example.TTCS_WebDatBan.repository;

import com.example.TTCS_WebDatBan.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findAllByOrderByCreatedAtDesc();
    long countByStatus(String status);
    List<Booking> findByCustomerPhoneOrderByCreatedAtDesc(String customerPhone);
    List<Booking> findByCustomerPhoneContainingAndStatusContainingOrderByCreatedAtDesc(
            String customerPhone,
            String status
    );

    List<Booking> findByCustomerPhoneContainingAndStatusContainingAndBookingDateOrderByCreatedAtDesc(
            String customerPhone,
            String status,
            LocalDate bookingDate
    );
    @Query("select count(b) from Booking b where b.restaurant.managerPhone = :managerPhone")
    long countByManagerPhone(@Param("managerPhone") String managerPhone);
    List<Booking> findByRestaurantIdOrderByCreatedAtDesc(Long restaurantId);
}