package com.example.TTCS_WebDatBan.repository;

import com.example.TTCS_WebDatBan.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import com.example.TTCS_WebDatBan.enums.RoleName;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByPhone(String phone);

    boolean existsByPhone(String phone);

    boolean existsByEmail(String email);
    long countByRole(RoleName role);
}