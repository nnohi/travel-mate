package com.dongyang.travelProject.repository;

import com.dongyang.travelProject.entity.CartItemEntity;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface CartItemRepository extends CrudRepository<CartItemEntity, Long> {
    List<CartItemEntity> findByMemberId(Long memberId);
    void deleteByMemberId(Long memberId);
}
