package com.dongyang.travelProject.repository;

import com.dongyang.travelProject.entity.TripPlanEntity;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface TripPlanRepository extends CrudRepository<TripPlanEntity, Long> {
    List<TripPlanEntity> findByMemberIdOrderByStartDateAsc(Long memberId);
}