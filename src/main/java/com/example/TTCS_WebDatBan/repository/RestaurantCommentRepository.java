package com.example.TTCS_WebDatBan.repository;

import com.example.TTCS_WebDatBan.entity.RestaurantComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RestaurantCommentRepository extends JpaRepository<RestaurantComment, Long> {

    List<RestaurantComment> findByRestaurantIdAndParentIsNullOrderByCreatedAtDesc(Long restaurantId);
    boolean existsByBookingId(Long bookingId);
    @Query("""
    SELECT AVG(c.rating)
    FROM RestaurantComment c
    WHERE c.restaurant.id = :restaurantId
    AND c.rating IS NOT NULL
""")
    Double getAverageRatingByRestaurantId(Long restaurantId);
    @Query("""
    SELECT COUNT(c)
    FROM RestaurantComment c
    WHERE c.restaurant.id = :restaurantId
    AND c.rating IS NOT NULL
""")
    long countRatingByRestaurantId(Long restaurantId);
}