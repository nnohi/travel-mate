package com.dongyang.travelProject.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "packing_items")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class PackingItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long tripPlanId;

    @Column(nullable = false)
    private String category; // 필수서류, 의류, 전자기기, 세면·상비약

    @Column(nullable = false)
    private String itemName;

    private boolean checked;
}