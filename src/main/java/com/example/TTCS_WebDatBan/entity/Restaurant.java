package com.example.TTCS_WebDatBan.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "restaurants")
@Getter
@Setter
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String city;

    private String address;

    private String cuisineType;

    private String serviceType;

    private String openingHours;

    private String priceRange;

    private Integer capacity;
    private String ownerEmail;
    private String managerPhone;

    private Boolean visible = true;

    private Boolean locked = false;
    private String videoUrl;
    private String ownerName;
    private String contactPhone;
    private Boolean featured = false;
    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    @Column(length = 2000)
    private String description;

    private String image;
    @Column(name = "approval_status")
    private String approvalStatus = "PENDING";
}