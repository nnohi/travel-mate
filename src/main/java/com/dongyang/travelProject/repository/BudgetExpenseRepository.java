package com.dongyang.travelProject.repository;

import com.dongyang.travelProject.entity.BudgetExpenseEntity;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface BudgetExpenseRepository extends CrudRepository<BudgetExpenseEntity, Long> {
    List<BudgetExpenseEntity> findByTripPlanIdOrderBySpentDateDescIdDesc(Long tripPlanId);
    void deleteByTripPlanId(Long tripPlanId);
}
