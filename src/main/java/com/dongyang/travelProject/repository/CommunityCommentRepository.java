package com.dongyang.travelProject.repository;

import com.dongyang.travelProject.entity.CommunityCommentEntity;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface CommunityCommentRepository extends CrudRepository<CommunityCommentEntity, Long> {
    List<CommunityCommentEntity> findByPostIdOrderByIdAsc(Long postId);
    void deleteByPostId(Long postId);
    void deleteByMemberId(Long memberId);
}
