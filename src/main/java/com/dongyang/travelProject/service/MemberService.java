package com.dongyang.travelProject.service;

import com.dongyang.travelProject.entity.CommunityPostEntity;
import com.dongyang.travelProject.entity.RentalEntity;
import com.dongyang.travelProject.entity.TripPlanEntity;
import com.dongyang.travelProject.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MemberService {

    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private TripPlanRepository tripPlanRepository;
    @Autowired
    private BudgetExpenseRepository budgetExpenseRepository;
    @Autowired
    private PackingItemRepository packingItemRepository;
    @Autowired
    private WishRepository wishRepository;
    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private RentalRepository rentalRepository;
    @Autowired
    private CommunityPostRepository communityPostRepository;
    @Autowired
    private CommunityCommentRepository communityCommentRepository;

    // 진행 중인 대여(예약/이용 중)가 있으면 탈퇴 불가
    public boolean hasActiveRental(Long memberId) {
        for (RentalEntity rental : rentalRepository.findByMemberIdOrderByIdDesc(memberId)) {
            if ("RESERVED".equals(rental.getStatus()) || "IN_USE".equals(rental.getStatus())) {
                return true;
            }
        }
        return false;
    }

    // 회원 탈퇴: 회원이 만든 데이터를 함께 삭제 (대여 완료/취소 이력은 주문 기록으로 보존)
    @Transactional
    public void withdraw(Long memberId) {
        // 여행 일정 + 일정에 딸린 예산 지출/준비물
        for (TripPlanEntity trip : tripPlanRepository.findByMemberIdOrderByStartDateAsc(memberId)) {
            budgetExpenseRepository.deleteByTripPlanId(trip.getId());
            packingItemRepository.deleteByTripPlanId(trip.getId());
            tripPlanRepository.deleteById(trip.getId());
        }

        // 찜, 장바구니
        wishRepository.deleteByMemberId(memberId);
        cartItemRepository.deleteByMemberId(memberId);

        // 커뮤니티: 내가 쓴 글(그 글의 댓글 포함) + 다른 글에 남긴 내 댓글
        List<CommunityPostEntity> posts = communityPostRepository.findByMemberId(memberId);
        for (CommunityPostEntity post : posts) {
            communityCommentRepository.deleteByPostId(post.getId());
            communityPostRepository.deleteById(post.getId());
        }
        communityCommentRepository.deleteByMemberId(memberId);

        memberRepository.deleteById(memberId);
    }
}
