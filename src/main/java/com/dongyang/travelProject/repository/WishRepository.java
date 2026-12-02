package com.dongyang.travelProject.repository;

import com.dongyang.travelProject.entity.WishEntity;
import org.springframework.data.repository.CrudRepository;
import java.util.List;
import java.util.Optional;

public interface WishRepository extends CrudRepository<WishEntity, Long> {
    List<WishEntity> findByMemberId(Long memberId);
    Optional<WishEntity> findByMemberIdAndCarrierId(Long memberId, Long carrierId);
    boolean existsByMemberIdAndCarrierId(Long memberId, Long carrierId);
    void deleteByMemberId(Long memberId);
}
