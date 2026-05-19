package com.example.TTCS_WebDatBan.repository;

import com.example.TTCS_WebDatBan.entity.RestaurantComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantCommentRepository extends JpaRepository<RestaurantComment, Long> {

    List<RestaurantComment> findByRestaurantIdAndParentIsNullOrderByCreatedAtDesc(Long restaurantId);
}