package com.dongyang.travelProject.controller;

import com.dongyang.travelProject.dto.RentalRequestDto;
import com.dongyang.travelProject.entity.MemberEntity;
import com.dongyang.travelProject.entity.RentalEntity;
import com.dongyang.travelProject.repository.RentalRepository;
import com.dongyang.travelProject.service.RentalService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/rentals")
public class RentalController {

    @Autowired
    private RentalService rentalService;
    @Autowired
    private RentalRepository rentalRepository;

        @PostMapping("/direct")
    public String directRent(RentalRequestDto dto,
                             HttpSession session, RedirectAttributes rttr) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        try {
            rentalService.rentDirect(loginMember, dto.getCarrierId(), dto.getTripPlanId(),
                    dto.getRentalStart(), dto.getRentalEnd(), dto.getReceiveMethod(),
                    dto.getDeliveryAddress(), dto.getPickupHub());
            rttr.addFlashAttribute("msg", "캐리어 대여 예약이 확정되었습니다!");
            return "redirect:/rentals/my";
        } catch (Exception e) {
            rttr.addFlashAttribute("error", e.getMessage());
            return "redirect:/carriers/" + dto.getCarrierId();
        }
    }

    @GetMapping("/my")
    public String myRentals(HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        model.addAttribute("loginMember", loginMember);
        model.addAttribute("rentals", rentalRepository.findByMemberIdOrderByIdDesc(loginMember.getId()));
        return "rentals/my";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, HttpSession session, RedirectAttributes rttr) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        RentalEntity rental = rentalRepository.findById(id).orElse(null);
        // 내 대여가 아니면 취소 불가
        if (rental == null || !rental.getMemberId().equals(loginMember.getId())) {
            rttr.addFlashAttribute("error", "본인의 대여 예약만 취소할 수 있습니다.");
            return "redirect:/rentals/my";
        }
        // 예약 상태(RESERVED)일 때만 취소 가능 (이용 중·반납 완료는 취소 불가)
        if (!"RESERVED".equals(rental.getStatus())) {
            rttr.addFlashAttribute("error", "예약 상태인 대여만 취소할 수 있습니다.");
            return "redirect:/rentals/my";
        }
        rental.setStatus("CANCELED");
        rentalRepository.save(rental);
        rttr.addFlashAttribute("msg", "대여 예약이 취소되었습니다.");
        return "redirect:/rentals/my";
    }

    @GetMapping("/admin")
    public String adminRentals(HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null || !loginMember.isAdmin()) return "redirect:/";

        model.addAttribute("loginMember", loginMember);
        model.addAttribute("rentals", rentalRepository.findAllByOrderByIdDesc());
        return "rentals/admin";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam String status,
                               HttpSession session, RedirectAttributes rttr) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null || !loginMember.isAdmin()) return "redirect:/";

        RentalEntity rental = rentalRepository.findById(id).orElse(null);
        if (rental == null) {
            throw new IllegalArgumentException("대여 내역을 찾을 수 없습니다.");
        }
        rental.setStatus(status);
        rentalRepository.save(rental);
        rttr.addFlashAttribute("msg", "상태가 변경되었습니다.");
        return "redirect:/rentals/admin";
    }
}