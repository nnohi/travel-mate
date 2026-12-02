package com.dongyang.travelProject.repository;

import com.dongyang.travelProject.entity.CommunityPostEntity;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface CommunityPostRepository extends CrudRepository<CommunityPostEntity, Long> {
    List<CommunityPostEntity> findAllByOrderByIdDesc();
    List<CommunityPostEntity> findByCategoryOrderByIdDesc(String category);
    List<CommunityPostEntity> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrderByIdDesc(String titleKeyword, String contentKeyword);
    List<CommunityPostEntity> findByMemberId(Long memberId);
}
