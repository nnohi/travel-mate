package com.dongyang.travelProject.repository;

import com.dongyang.travelProject.entity.MemberEntity;
import org.springframework.data.repository.CrudRepository;
import java.util.Optional;

public interface MemberRepository extends CrudRepository<MemberEntity, Long> {
    Optional<MemberEntity> findByLoginId(String loginId);
    boolean existsByLoginId(String loginId);
}