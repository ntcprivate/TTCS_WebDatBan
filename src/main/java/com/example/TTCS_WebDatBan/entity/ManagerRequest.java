package com.example.TTCS_WebDatBan.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "manager_requests")
public class ManagerRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;

    private String phone;

    private String citizenId;

    private String email;

    @Column(columnDefinition = "TEXT")
    private String reason;

    private String status; // PENDING, APPROVED, REJECTED

    private LocalDateTime createdAt;
}