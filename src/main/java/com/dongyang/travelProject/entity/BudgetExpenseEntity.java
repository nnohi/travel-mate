package com.dongyang.travelProject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "budget_expenses")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class BudgetExpenseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long tripPlanId;

    @Column(nullable = false)
    private String category; // 항공, 숙박, 식비, 교통, 쇼핑, 기타

    @Column(nullable = false)
    private String itemName;

    private int amount;

    private LocalDate spentDate;
}