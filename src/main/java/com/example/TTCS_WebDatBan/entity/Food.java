package com.example.TTCS_WebDatBan.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "foods")
@Getter
@Setter
public class Food {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Integer price;

    @Column(length = 1000)
    private String description;

    private String image;

    private Boolean showOnHome = false;


    @ManyToOne
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;
}