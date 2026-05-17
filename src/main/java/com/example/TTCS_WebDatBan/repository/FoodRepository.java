package com.example.TTCS_WebDatBan.repository;

import com.example.TTCS_WebDatBan.entity.Food;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface FoodRepository extends JpaRepository<Food, Long> {

    List<Food> findByShowOnHomeTrue();

    List<Food> findByRestaurantId(Long restaurantId);
    List<Food> findByNameContainingAndPriceLessThanEqual(String name, Integer price);
    List<Food> findByNameContaining(String name);
    @Query("select count(f) from Food f where f.restaurant.managerPhone = :managerPhone")
    long countByManagerPhone(@Param("managerPhone") String managerPhone);
    List<Food> findByRestaurantApprovalStatusAndRestaurantVisibleTrueAndRestaurantLockedFalse(
            String approvalStatus
    );

    List<Food> findByNameContainingAndRestaurantApprovalStatusAndRestaurantVisibleTrueAndRestaurantLockedFalse(
            String keyword,
            String approvalStatus
    );
}