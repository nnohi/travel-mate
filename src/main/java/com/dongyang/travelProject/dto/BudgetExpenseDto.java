package com.dongyang.travelProject.dto;

import com.dongyang.travelProject.entity.BudgetExpenseEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BudgetExpenseDto {

    private String category;
    private String itemName;
    private int amount;
    private LocalDate spentDate;

    public BudgetExpenseEntity toEntity(Long tripPlanId) {
        LocalDate date = (spentDate != null) ? spentDate : LocalDate.now();
        return new BudgetExpenseEntity(null, tripPlanId, category, itemName, amount, date);
    }
}