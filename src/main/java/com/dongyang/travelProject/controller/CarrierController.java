package com.dongyang.travelProject.controller;

import com.dongyang.travelProject.dto.CarrierDto;
import com.dongyang.travelProject.entity.CarrierEntity;
import com.dongyang.travelProject.entity.MemberEntity;
import com.dongyang.travelProject.entity.TripPlanEntity;
import com.dongyang.travelProject.repository.CarrierRepository;
import com.dongyang.travelProject.repository.TripPlanRepository;
import com.dongyang.travelProject.repository.WishRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/carriers")
public class CarrierController {

    @Autowired
    private CarrierRepository carrierRepository;
    @Autowired
    private TripPlanRepository tripPlanRepository;
    @Autowired
    private WishRepository wishRepository;

    @GetMapping
    public String list(@RequestParam(required = false) Integer sizeInch,
                       @RequestParam(required = false) Long tripPlanId,
                       HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        model.addAttribute("loginMember", loginMember);

        Iterable<CarrierEntity> carriers = (sizeInch != null && sizeInch > 0)
                ? carrierRepository.findBySizeInch(sizeInch)
                : carrierRepository.findAll();

        // 선택한 일정은 내 일정일 때만 표시
        if (tripPlanId != null && loginMember != null) {
            TripPlanEntity selectedTrip = tripPlanRepository.findById(tripPlanId).orElse(null);
            if (selectedTrip != null && selectedTrip.getMemberId().equals(loginMember.getId())) {
                model.addAttribute("selectedTrip", selectedTrip);
            }
        }

        model.addAttribute("carriers", carriers);
        model.addAttribute("tripPlanId", tripPlanId);
        return "carriers/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id,
                         @RequestParam(required = false) Long tripPlanId,
                         HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        CarrierEntity carrier = carrierRepository.findById(id).orElse(null);
        if (carrier == null) {
            throw new IllegalArgumentException("캐리어를 찾을 수 없습니다.");
        }

        boolean isWished = false;
        if (loginMember != null) {
            isWished = wishRepository.existsByMemberIdAndCarrierId(loginMember.getId(), id);
            List<TripPlanEntity> myTrips = tripPlanRepository.findByMemberIdOrderByStartDateAsc(loginMember.getId());
            model.addAttribute("myTrips", myTrips);
        }

        // 선택한 일정은 내 일정일 때만 표시
        if (tripPlanId != null && loginMember != null) {
            TripPlanEntity selectedTrip = tripPlanRepository.findById(tripPlanId).orElse(null);
            if (selectedTrip != null && selectedTrip.getMemberId().equals(loginMember.getId())) {
                model.addAttribute("selectedTrip", selectedTrip);
            }
        }

        model.addAttribute("loginMember", loginMember);
        model.addAttribute("carrier", carrier);
        model.addAttribute("isWished", isWished);
        return "carriers/detail";
    }

    @GetMapping("/new")
    public String newCarrierForm(HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null || !loginMember.isAdmin()) return "redirect:/carriers";

        model.addAttribute("loginMember", loginMember);
        return "carriers/new";
    }

        @PostMapping("/new")
    public String newCarrierForm(CarrierDto dto, HttpSession session) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null || !loginMember.isAdmin()) return "redirect:/carriers";

        //1. dto -> CarrierEntity
        CarrierEntity carrier = dto.toEntity();
        if (carrier.getImageUrl() == null || carrier.getImageUrl().isBlank()) {
            carrier.setImageUrl("https://images.unsplash.com/photo-1565026057447-bc90a3dceb87?auto=format&fit=crop&w=600&q=80");
        }
        //2. 레파지터리.save()
        carrierRepository.save(carrier);
        return "redirect:/carriers";
    }
}