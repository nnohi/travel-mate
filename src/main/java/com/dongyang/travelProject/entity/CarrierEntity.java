package com.dongyang.travelProject.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "carriers")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class CarrierEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String brand;

    private int sizeInch; // 20, 24, 26, 28

    private String color;

    private int dailyPrice; // 1일 대여료

    private String imageUrl;

    @Column(length = 500)
    private String description;
}