package com.dongyang.travelProject.service;

import com.dongyang.travelProject.dto.BudgetExpenseDto;
import com.dongyang.travelProject.dto.CommunityPostDto;
import com.dongyang.travelProject.entity.*;
import com.dongyang.travelProject.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class TravelFeatureService {

    @Autowired
    private TripPlanRepository tripPlanRepository;
    @Autowired
    private BudgetExpenseRepository budgetExpenseRepository;
    @Autowired
    private PackingItemRepository packingItemRepository;
    @Autowired
    private CommunityPostRepository communityPostRepository;
    @Autowired
    private CommunityCommentRepository communityCommentRepository;
    @Autowired
    private RentalRepository rentalRepository;

    private final RestTemplate restTemplate = new RestTemplate();

    // ==================== 여행 일정 삭제 ====================
    // 일정에 딸린 지출 내역과 준비물을 먼저 지우고 일정을 삭제 (한 묶음으로 처리)
    @Transactional
    public void deleteTrip(Long tripId) {
        budgetExpenseRepository.deleteByTripPlanId(tripId);
        packingItemRepository.deleteByTripPlanId(tripId);
        tripPlanRepository.deleteById(tripId);
    }

    // ==================== ③ 예산 관리 ====================
    @Transactional
    public void updateTotalBudget(Long tripId, int totalBudget) {
        TripPlanEntity trip = tripPlanRepository.findById(tripId).orElse(null);
        if (trip == null) {
            throw new IllegalArgumentException("여행 일정을 찾을 수 없습니다.");
        }
        trip.setTotalBudget(Math.max(0, totalBudget));
        tripPlanRepository.save(trip);
    }

    @Transactional
    public void addExpense(Long tripId, BudgetExpenseDto dto) {
        if (dto.getAmount() < 0) {
            throw new IllegalArgumentException("지출 금액은 0원 이상이어야 합니다.");
        }
        budgetExpenseRepository.save(dto.toEntity(tripId));
    }

    @Transactional
    public void deleteExpense(Long expenseId) {
        budgetExpenseRepository.deleteById(expenseId);
    }

    public int calculateTotalSpent(List<BudgetExpenseEntity> expenses) {
        int sum = 0;
        for (BudgetExpenseEntity e : expenses) {
            sum += e.getAmount();
        }
        return sum;
    }

    public int calculateBudgetPercent(int totalBudget, int totalSpent) {
        if (totalBudget <= 0) return 0;
        return Math.min(100, (int) Math.round((totalSpent * 100.0) / totalBudget));
    }

    // ==================== ④ 준비물 관리 ====================
    @Transactional
    public void createDefaultPackingItems(Long tripId) {
        if (!packingItemRepository.findByTripPlanIdOrderByIdAsc(tripId).isEmpty()) return;
        packingItemRepository.save(new PackingItemEntity(null, tripId, "필수서류", "여권 및 항공권 E-티켓", false));
        packingItemRepository.save(new PackingItemEntity(null, tripId, "전자기기", "멀티 어댑터 및 보조배터리", false));
        packingItemRepository.save(new PackingItemEntity(null, tripId, "세면·상비약", "개인 상비약 및 세면도구", false));
    }

    @Transactional
    public void addPackingItem(Long tripId, String category, String itemName) {
        String cat = (category == null || category.isBlank()) ? "필수서류" : category;
        packingItemRepository.save(new PackingItemEntity(null, tripId, cat, itemName.trim(), false));
    }

    @Transactional
    public void togglePackingItem(Long itemId) {
        PackingItemEntity item = packingItemRepository.findById(itemId).orElse(null);
        if (item == null) {
            throw new IllegalArgumentException("준비물 항목을 찾을 수 없습니다.");
        }
        item.setChecked(!item.isChecked());
        packingItemRepository.save(item);
    }

    @Transactional
    public void deletePackingItem(Long itemId) {
        packingItemRepository.deleteById(itemId);
    }

    public int calculatePackingPercent(List<PackingItemEntity> items) {
        if (items == null || items.isEmpty()) return 0;
        long done = 0;
        for (PackingItemEntity item : items) {
            if (item.isChecked()) done++;
        }
        return (int) Math.round((done * 100.0) / items.size());
    }

    // ==================== ⑥ 여행 정보 (Open-Meteo 실시간 날씨 API) ====================
    @SuppressWarnings("unchecked")
    public String fetchCurrentWeatherSummary(Double lat, Double lon) {
        if (lat == null || lon == null) {
            return "날씨 좌표 정보 없음";
        }
        try {
            String url = "https://api.open-meteo.com/v1/forecast?latitude=" + lat
                    + "&longitude=" + lon + "&current_weather=true";
            Map response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.get("current_weather") instanceof Map) {
                Map cw = (Map) response.get("current_weather");
                Object temp = cw.get("temperature");
                Object wind = cw.get("windspeed");
                int code = 0;
                if (cw.get("weathercode") instanceof Number) {
                    code = ((Number) cw.get("weathercode")).intValue();
                }
                String status = convertWeatherCode(code);
                return status + " · 현재 기온 " + temp + "°C (풍속 " + wind + "km/h)";
            }
        } catch (Exception e) {
            // 방화벽/오프라인 환경 예외 방어
        }
        return "맑음 · 현재 기온 18.5°C (기본 기상 데이터)";
    }

    private String convertWeatherCode(int code) {
        if (code == 0) return "맑음";
        if (code <= 3) return "구름 조금";
        if (code <= 48) return "안개";
        if (code <= 67) return "비";
        if (code <= 77) return "눈";
        return "소나기";
    }

    // ==================== ⑦ 커뮤니티 (게시글 · Q&A · 댓글) ====================
    public List<CommunityPostEntity> searchPosts(String category, String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            return communityPostRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrderByIdDesc(kw, kw);
        }
        if (category != null && !category.isBlank() && !"ALL".equals(category)) {
            return communityPostRepository.findByCategoryOrderByIdDesc(category);
        }
        return communityPostRepository.findAllByOrderByIdDesc();
    }

    @Transactional
    public CommunityPostEntity getPostAndIncreaseView(Long postId) {
        CommunityPostEntity post = communityPostRepository.findById(postId).orElse(null);
        if (post == null) {
            throw new IllegalArgumentException("게시글을 찾을 수 없습니다.");
        }
        post.setViewCount(post.getViewCount() + 1);
        return communityPostRepository.save(post);
    }

    @Transactional
    public void createPost(MemberEntity member, CommunityPostDto dto) {
        communityPostRepository.save(dto.toEntity(member));
    }

    @Transactional
    public void updatePost(Long postId, MemberEntity member, CommunityPostDto dto) {
        CommunityPostEntity post = communityPostRepository.findById(postId).orElse(null);
        if (post == null) {
            throw new IllegalArgumentException("게시글을 찾을 수 없습니다.");
        }
        if (!post.getMemberId().equals(member.getId()) && !member.isAdmin()) {
            throw new IllegalStateException("본인 작성 글만 수정할 수 있습니다.");
        }
        post.setCategory(dto.getCategory());
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        communityPostRepository.save(post);
    }

    @Transactional
    public void deletePost(Long postId, MemberEntity member) {
        CommunityPostEntity post = communityPostRepository.findById(postId).orElse(null);
        if (post == null) {
            throw new IllegalArgumentException("게시글을 찾을 수 없습니다.");
        }
        if (!post.getMemberId().equals(member.getId()) && !member.isAdmin()) {
            throw new IllegalStateException("본인 작성 글만 삭제할 수 있습니다.");
        }
        communityCommentRepository.deleteByPostId(postId);
        communityPostRepository.delete(post);
    }

    @Transactional
    public void addComment(Long postId, MemberEntity member, String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("댓글 내용을 입력해 주세요.");
        }
        CommunityCommentEntity comment = new CommunityCommentEntity(
                null, postId, member.getId(), member.getName(), content.trim(), LocalDateTime.now()
        );
        communityCommentRepository.save(comment);
    }

    @Transactional
    public void deleteComment(Long commentId, MemberEntity member) {
        CommunityCommentEntity comment = communityCommentRepository.findById(commentId).orElse(null);
        if (comment == null) {
            throw new IllegalArgumentException("댓글을 찾을 수 없습니다.");
        }
        if (!comment.getMemberId().equals(member.getId()) && !member.isAdmin()) {
            throw new IllegalStateException("본인 댓글만 삭제할 수 있습니다.");
        }
        communityCommentRepository.delete(comment);
    }

    // ==================== ① 마이페이지 통계용 ====================
    public List<RentalEntity> getMemberRentals(Long memberId) {
        List<RentalEntity> result = new ArrayList<>();
        for (RentalEntity r : rentalRepository.findAll()) {
            if (memberId.equals(r.getMemberId())) {
                result.add(r);
            }
        }
        return result;
    }
}