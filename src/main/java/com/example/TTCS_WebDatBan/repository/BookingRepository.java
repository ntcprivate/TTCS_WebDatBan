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
    @Query("""
    SELECT COALESCE(SUM(b.totalAmount), 0)
    FROM Booking b
    WHERE b.restaurant.managerPhone = :managerPhone
      AND b.status = 'Đã hoàn thành'
      AND MONTH(b.bookingDate) = MONTH(CURRENT_DATE)
      AND YEAR(b.bookingDate) = YEAR(CURRENT_DATE)
    """)
    long getMonthlyRevenueByManagerPhone(@Param("managerPhone") String managerPhone);
    @Query("""
    SELECT COALESCE(SUM(b.totalAmount), 0)
    FROM Booking b
    WHERE b.restaurant.id = :restaurantId
      AND b.status = 'Đã hoàn thành'
      AND MONTH(b.bookingDate) = MONTH(CURRENT_DATE)
      AND YEAR(b.bookingDate) = YEAR(CURRENT_DATE)
""")
    long getMonthlyRevenueByRestaurantId(@Param("restaurantId") Long restaurantId);
    @Query("""
    SELECT COALESCE(SUM(b.totalAmount), 0)
    FROM Booking b
    WHERE b.restaurant.managerPhone = :managerPhone
      AND b.status = 'Đã hoàn thành'
      AND MONTH(b.bookingDate) = :month
      AND YEAR(b.bookingDate) = :year
""")
    long getRevenueByManagerPhoneAndMonth(
            @Param("managerPhone") String managerPhone,
            @Param("month") int month,
            @Param("year") int year
    );
    @Query("""
    SELECT COALESCE(SUM(b.totalAmount), 0)
    FROM Booking b
    WHERE b.restaurant.id = :restaurantId
      AND b.status = 'Đã hoàn thành'
      AND MONTH(b.bookingDate) = :month
      AND YEAR(b.bookingDate) = :year
""")
    long getRevenueByRestaurantIdAndMonth(
            @Param("restaurantId") Long restaurantId,
            @Param("month") int month,
            @Param("year") int year
    );
    @Query("""
    SELECT COALESCE(SUM(b.totalAmount), 0)
    FROM Booking b
    WHERE b.status = 'Đã hoàn thành'
      AND MONTH(b.bookingDate) = :month
      AND YEAR(b.bookingDate) = :year
""")
    long getRevenueByMonth(
            @Param("month") int month,
            @Param("year") int year
    );
    boolean existsByRestaurantIdAndCustomerPhoneAndStatusIn(
            Long restaurantId,
            String customerPhone,
            List<String> statuses
    );

}