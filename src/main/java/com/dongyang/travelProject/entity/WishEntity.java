package com.dongyang.travelProject.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "wishes")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class WishEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private Long carrierId;

    private String carrierName;
    private int sizeInch;
    private int dailyPrice;
    private String imageUrl;
}