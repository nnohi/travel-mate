package com.dongyang.travelProject.repository;

import com.dongyang.travelProject.entity.CarrierEntity;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface CarrierRepository extends CrudRepository<CarrierEntity, Long> {
    List<CarrierEntity> findBySizeInch(int sizeInch);
}