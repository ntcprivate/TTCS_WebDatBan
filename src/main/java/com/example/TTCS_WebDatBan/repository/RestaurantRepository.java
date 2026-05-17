package com.example.TTCS_WebDatBan.repository;

import com.example.TTCS_WebDatBan.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findByFeaturedTrue();

    List<Restaurant> findByCityContainingAndCuisineTypeContainingAndServiceTypeContainingAndPriceRangeContaining(
            String city,
            String cuisineType,
            String serviceType,
            String priceRange
    );
    List<Restaurant> findByManagerPhone(String managerPhone);

    List<Restaurant> findByManagerPhoneAndLockedFalse(String managerPhone);
    List<Restaurant> findByManagerPhoneAndApprovalStatusNot(String managerPhone, String approvalStatus);
    List<Restaurant> findByApprovalStatusNot(String approvalStatus);
    List<Restaurant> findByApprovalStatusOrderByIdDesc(String approvalStatus);
    List<Restaurant> findByVisibleTrueAndLockedFalse();
    List<Restaurant> findByFeaturedTrueAndVisibleTrueAndLockedFalse();
    List<Restaurant> findByCityContainingAndCuisineTypeContainingAndServiceTypeContainingAndPriceRangeContainingAndVisibleTrueAndLockedFalse(
            String city,
            String cuisineType,
            String serviceType,
            String priceRange
    );
    long countByApprovalStatus(String approvalStatus);

}