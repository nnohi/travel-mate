package com.dongyang.travelProject.controller;

import com.dongyang.travelProject.dto.BudgetExpenseDto;
import com.dongyang.travelProject.dto.TripPlanDto;
import com.dongyang.travelProject.dto.PackingItemDto;
import com.dongyang.travelProject.entity.*;
import com.dongyang.travelProject.repository.*;
import com.dongyang.travelProject.service.TravelFeatureService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/trips")
public class TripPlanController {

    @Autowired
    private TripPlanRepository tripPlanRepository;
    @Autowired
    private CarrierRepository carrierRepository;
    @Autowired
    private BudgetExpenseRepository budgetExpenseRepository;
    @Autowired
    private PackingItemRepository packingItemRepository;
    @Autowired
    private TravelFeatureService travelFeatureService;

    @GetMapping
    public String list(HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        model.addAttribute("loginMember", loginMember);
        model.addAttribute("trips", tripPlanRepository.findByMemberIdOrderByStartDateAsc(loginMember.getId()));
        return "trips/list";
    }

    @GetMapping("/new")
    public String newForm(HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        model.addAttribute("loginMember", loginMember);
        return "trips/new";
    }

        @PostMapping("/new")
    public String create(TripPlanDto dto,
                         HttpSession session,
                         RedirectAttributes rttr) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        if (dto.getTitle() == null || dto.getCountry() == null || dto.getCity() == null
                || dto.getStartDate() == null || dto.getEndDate() == null) {
            rttr.addFlashAttribute("error", "여행 제목, 국가, 도시, 출발일, 귀국일을 모두 입력해 주세요.");
            return "redirect:/trips/new";
        }
        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            rttr.addFlashAttribute("error", "귀국일은 출발일보다 빠를 수 없습니다.");
            return "redirect:/trips/new";
        }

        //1. dto -> TripPlanEntity
        TripPlanEntity trip = dto.toEntity(loginMember.getId());
        //2. 레파지터리.save()
        TripPlanEntity saved = tripPlanRepository.save(trip);
        travelFeatureService.createDefaultPackingItems(saved.getId()); // 기본 필수 준비물 자동 세팅
        return "redirect:/trips/" + saved.getId();
    }

    // ===== 헤더 [예산 관리] 버튼 : 예산 관리 전용 페이지 =====
    @GetMapping("/budget")
    public String budgetPage(@RequestParam(required = false) Long tripId, HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        List<TripPlanEntity> trips = tripPlanRepository.findByMemberIdOrderByStartDateAsc(loginMember.getId());
        TripPlanEntity trip = pickTrip(trips, tripId);

        model.addAttribute("loginMember", loginMember);
        model.addAttribute("hasTrip", trip != null);
        if (trip != null) {
            model.addAttribute("tripOptions", buildTripOptions(trips, trip.getId()));
            model.addAttribute("trip", trip);
            addBudgetAttributes(model, trip);
            model.addAttribute("from", "budget");
        }
        return "trips/budget";
    }

    // ===== 헤더 [준비물 체크] 버튼 : 준비물 체크 전용 페이지 =====
    @GetMapping("/packing")
    public String packingPage(@RequestParam(required = false) Long tripId, HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        List<TripPlanEntity> trips = tripPlanRepository.findByMemberIdOrderByStartDateAsc(loginMember.getId());
        TripPlanEntity trip = pickTrip(trips, tripId);

        model.addAttribute("loginMember", loginMember);
        model.addAttribute("hasTrip", trip != null);
        if (trip != null) {
            model.addAttribute("tripOptions", buildTripOptions(trips, trip.getId()));
            model.addAttribute("trip", trip);
            addPackingAttributes(model, trip);
            model.addAttribute("from", "packing");
        }
        return "trips/packing";
    }

    // ===== 일정 상세 : 일정 + 날씨 + 캐리어 + 예산 + 준비물 전부 표시 =====
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        // 내 일정이 아니면(다른 회원의 일정 번호를 주소에 넣은 경우) 목록으로 돌려보냄
        TripPlanEntity trip = findMyTrip(id, session);
        if (trip == null) return "redirect:/trips";

        // ⑤ 박수 기반 추천 캐리어
        List<CarrierEntity> recommendedList = carrierRepository.findBySizeInch(trip.getRecommendedInch());
        CarrierEntity recommendedCarrier = recommendedList.isEmpty() ? null : recommendedList.get(0);

        // ⑥ 여행지 좌표 기반 실시간 날씨
        String currentWeather = travelFeatureService.fetchCurrentWeatherSummary(trip.getLatitude(), trip.getLongitude());

        model.addAttribute("loginMember", loginMember);
        model.addAttribute("trip", trip);
        model.addAttribute("recommendedCarrier", recommendedCarrier);
        model.addAttribute("currentWeather", currentWeather);
        model.addAttribute("from", ""); // 상세 페이지에서 처리 후엔 상세 페이지로 복귀
        addBudgetAttributes(model, trip);   // ③ 예산 분석 데이터
        addPackingAttributes(model, trip);  // ④ 준비물 체크리스트 데이터
        return "trips/detail";
    }

    // ---------- 공통 헬퍼 ----------
    // 로그인한 회원 본인의 일정인지 확인 : 본인 일정이면 일정을, 아니면 null 을 돌려줌
    private TripPlanEntity findMyTrip(Long id, HttpSession session) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return null;
        TripPlanEntity trip = tripPlanRepository.findById(id).orElse(null);
        if (trip == null || !trip.getMemberId().equals(loginMember.getId())) return null;
        return trip;
    }

    private void addBudgetAttributes(Model model, TripPlanEntity trip) {
        List<BudgetExpenseEntity> expenses = budgetExpenseRepository.findByTripPlanIdOrderBySpentDateDescIdDesc(trip.getId());
        int totalSpent = travelFeatureService.calculateTotalSpent(expenses);
        int remainingBudget = trip.getTotalBudget() - totalSpent;
        model.addAttribute("expenses", expenses);
        model.addAttribute("totalSpent", totalSpent);
        model.addAttribute("remainingBudget", remainingBudget);
        model.addAttribute("isOverBudget", remainingBudget < 0);
        model.addAttribute("budgetPercent", travelFeatureService.calculateBudgetPercent(trip.getTotalBudget(), totalSpent));
    }

    private void addPackingAttributes(Model model, TripPlanEntity trip) {
        List<PackingItemEntity> packingItems = packingItemRepository.findByTripPlanIdOrderByIdAsc(trip.getId());
        model.addAttribute("packingItems", packingItems);
        model.addAttribute("packingPercent", travelFeatureService.calculatePackingPercent(packingItems));
    }

    // tripId 가 없거나 내 일정이 아니면 가장 가까운 첫 일정을 선택
    private TripPlanEntity pickTrip(List<TripPlanEntity> trips, Long tripId) {
        if (trips.isEmpty()) return null;
        if (tripId != null) {
            for (TripPlanEntity t : trips) {
                if (t.getId().equals(tripId)) return t;
            }
        }
        return trips.get(0);
    }

    // 일정 선택 드롭다운용 목록 (선택된 항목 표시)
    private List<Map<String, Object>> buildTripOptions(List<TripPlanEntity> trips, Long selectedId) {
        List<Map<String, Object>> options = new ArrayList<>();
        for (TripPlanEntity t : trips) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", t.getId());
            m.put("label", t.getTitle() + " (" + t.getStartDate() + " ~ " + t.getEndDate() + ")");
            m.put("selected", t.getId().equals(selectedId));
            options.add(m);
        }
        return options;
    }

    // 처리 후 돌아갈 곳: 예산/준비물 전용 페이지에서 왔으면 그 페이지로, 아니면 일정 상세로
    private String backTo(Long id, String from) {
        if ("budget".equals(from)) return "redirect:/trips/budget?tripId=" + id;
        if ("packing".equals(from)) return "redirect:/trips/packing?tripId=" + id;
        return "redirect:/trips/" + id;
    }

    // ③ 예산 총액 수정
    @PostMapping("/{id}/budget/total")
    public String updateBudget(@PathVariable Long id, @RequestParam int totalBudget,
                               @RequestParam(required = false) String from,
                               HttpSession session, RedirectAttributes rttr) {
        if (findMyTrip(id, session) == null) return "redirect:/trips";
        travelFeatureService.updateTotalBudget(id, totalBudget);
        rttr.addFlashAttribute("msg", "목표 예산이 수정되었습니다.");
        return backTo(id, from);
    }

    // ③ 예산 지출 내역 추가 (DTO 사용)
    @PostMapping("/{id}/budget/expenses")
    public String addExpense(@PathVariable Long id, BudgetExpenseDto dto,
                             @RequestParam(required = false) String from,
                             HttpSession session, RedirectAttributes rttr) {
        if (findMyTrip(id, session) == null) return "redirect:/trips";
        travelFeatureService.addExpense(id, dto);
        rttr.addFlashAttribute("msg", "지출 내역이 등록되었습니다.");
        return backTo(id, from);
    }

    // ③ 예산 지출 내역 삭제
    @PostMapping("/{id}/budget/expenses/{expenseId}/delete")
    public String deleteExpense(@PathVariable Long id, @PathVariable Long expenseId,
                                @RequestParam(required = false) String from, HttpSession session) {
        if (findMyTrip(id, session) == null) return "redirect:/trips";
        // 이 일정에 속한 지출일 때만 삭제
        BudgetExpenseEntity expense = budgetExpenseRepository.findById(expenseId).orElse(null);
        if (expense != null && expense.getTripPlanId().equals(id)) {
            travelFeatureService.deleteExpense(expenseId);
        }
        return backTo(id, from);
    }

    // ④ 준비물 항목 추가
        @PostMapping("/{id}/packing")
    public String addPacking(@PathVariable Long id,
                             PackingItemDto dto,
                             @RequestParam(required = false) String from,
                             HttpSession session,
                             RedirectAttributes rttr) {
        if (findMyTrip(id, session) == null) return "redirect:/trips";
        travelFeatureService.addPackingItem(id, dto.getCategory(), dto.getItemName());
        rttr.addFlashAttribute("msg", "준비물이 추가되었습니다.");
        return backTo(id, from);
    }

    // ④ 준비물 체크 완료 토글
    @PostMapping("/{id}/packing/{itemId}/toggle")
    public String togglePacking(@PathVariable Long id, @PathVariable Long itemId,
                                @RequestParam(required = false) String from, HttpSession session) {
        if (findMyTrip(id, session) == null) return "redirect:/trips";
        if (isItemOfTrip(itemId, id)) {
            travelFeatureService.togglePackingItem(itemId);
        }
        return backTo(id, from);
    }

    // ④ 준비물 삭제
    @PostMapping("/{id}/packing/{itemId}/delete")
    public String deletePacking(@PathVariable Long id, @PathVariable Long itemId,
                                @RequestParam(required = false) String from, HttpSession session) {
        if (findMyTrip(id, session) == null) return "redirect:/trips";
        if (isItemOfTrip(itemId, id)) {
            travelFeatureService.deletePackingItem(itemId);
        }
        return backTo(id, from);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        // 내 일정일 때만 삭제 (일정에 딸린 지출·준비물도 함께 삭제)
        if (findMyTrip(id, session) != null) {
            travelFeatureService.deleteTrip(id);
        }
        return "redirect:/trips";
    }

    // 준비물 항목이 이 일정에 속한 것인지 확인
    private boolean isItemOfTrip(Long itemId, Long tripId) {
        PackingItemEntity item = packingItemRepository.findById(itemId).orElse(null);
        return item != null && item.getTripPlanId().equals(tripId);
    }
}