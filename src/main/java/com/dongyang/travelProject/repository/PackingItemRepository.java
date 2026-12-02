package com.dongyang.travelProject.repository;

import com.dongyang.travelProject.entity.PackingItemEntity;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface PackingItemRepository extends CrudRepository<PackingItemEntity, Long> {
    List<PackingItemEntity> findByTripPlanIdOrderByIdAsc(Long tripPlanId);
    void deleteByTripPlanId(Long tripPlanId);
}
