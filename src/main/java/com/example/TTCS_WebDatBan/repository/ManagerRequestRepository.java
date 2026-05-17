package com.example.TTCS_WebDatBan.repository;

import com.example.TTCS_WebDatBan.entity.ManagerRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface    ManagerRequestRepository extends JpaRepository<ManagerRequest, Long> {

    Optional<ManagerRequest> findTopByPhoneOrderByCreatedAtDesc(String phone);
}