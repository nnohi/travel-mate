package com.dongyang.travelProject.controller;

import com.dongyang.travelProject.dto.MemberDto;
import com.dongyang.travelProject.dto.LoginDto;
import com.dongyang.travelProject.dto.MemberUpdateDto;
import com.dongyang.travelProject.entity.MemberEntity;
import com.dongyang.travelProject.entity.RentalEntity;
import com.dongyang.travelProject.entity.TripPlanEntity;
import com.dongyang.travelProject.repository.MemberRepository;
import com.dongyang.travelProject.repository.TripPlanRepository;
import com.dongyang.travelProject.repository.WishRepository;
import com.dongyang.travelProject.service.MemberService;
import com.dongyang.travelProject.service.TravelFeatureService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/members")
public class MemberController {

    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private TripPlanRepository tripPlanRepository;
    @Autowired
    private WishRepository wishRepository;
    @Autowired
    private TravelFeatureService travelFeatureService;
    @Autowired
    private MemberService memberService;

    @GetMapping("/login")
    public String loginForm(HttpSession session, Model model) {
        model.addAttribute("loginMember", session.getAttribute("loginMember"));
        return "members/login";
    }

        @PostMapping("/login")
    public String login(LoginDto dto,
                        HttpSession session,
                        RedirectAttributes rttr) {
        MemberEntity member = memberRepository.findByLoginId(dto.getLoginId()).orElse(null);
        if (member == null || !member.getPassword().equals(dto.getPassword())) {
            rttr.addFlashAttribute("error", "아이디 또는 비밀번호가 일치하지 않습니다.");
            return "redirect:/members/login";
        }
        session.setAttribute("loginMember", member);
        return "redirect:/";
    }

    @GetMapping("/register")
    public String registerForm(HttpSession session, Model model) {
        model.addAttribute("loginMember", session.getAttribute("loginMember"));
        return "members/register";
    }

        @PostMapping("/register")
    public String register(MemberDto dto, RedirectAttributes rttr) {
        if (dto.getLoginId() == null || dto.getPassword() == null
                || dto.getName() == null || dto.getPhone() == null) {
            rttr.addFlashAttribute("error", "모든 항목을 입력해 주세요.");
            return "redirect:/members/register";
        }
        if (memberRepository.existsByLoginId(dto.getLoginId())) {
            rttr.addFlashAttribute("error", "이미 사용 중인 아이디입니다.");
            return "redirect:/members/register";
        }
        //1. dto -> MemberEntity
        MemberEntity member = dto.toEntity();
        //2. 레파지터리.save()
        memberRepository.save(member);
        rttr.addFlashAttribute("msg", "회원가입이 완료되었습니다. 로그인해 주세요!");
        return "redirect:/members/login";
    }

    // ① 회원 관리 - 마이페이지 조회
    @GetMapping("/mypage")
    public String mypage(HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        List<TripPlanEntity> myTrips = tripPlanRepository.findByMemberIdOrderByStartDateAsc(loginMember.getId());
        List<RentalEntity> myRentals = travelFeatureService.getMemberRentals(loginMember.getId());
        int wishCount = wishRepository.findByMemberId(loginMember.getId()).size();

        model.addAttribute("loginMember", loginMember);
        model.addAttribute("tripCount", myTrips.size());
        model.addAttribute("rentalCount", myRentals.size());
        model.addAttribute("wishCount", wishCount);
        model.addAttribute("myTrips", myTrips);
        return "members/mypage";
    }

    // ① 회원 관리 - 마이페이지 내 정보 수정
        @PostMapping("/mypage/update")
    public String updateProfile(MemberUpdateDto dto,
                                HttpSession session,
                                RedirectAttributes rttr) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        MemberEntity member = memberRepository.findById(loginMember.getId()).orElse(null);
        if (member == null) {
            throw new IllegalArgumentException("회원 정보를 찾을 수 없습니다.");
        }
        if (dto.getName() != null) member.setName(dto.getName());
        if (dto.getPhone() != null) member.setPhone(dto.getPhone());
        String newPassword = dto.getNewPassword();
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            member.setPassword(newPassword.trim());
        }
        MemberEntity updated = memberRepository.save(member);
        session.setAttribute("loginMember", updated);

        rttr.addFlashAttribute("msg", "회원 정보가 수정되었습니다.");
        return "redirect:/members/mypage";
    }

    // 회원 탈퇴 (비밀번호 확인 후 삭제)
    @PostMapping("/withdraw")
    public String withdraw(@RequestParam String password,
                           HttpSession session,
                           RedirectAttributes rttr) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        MemberEntity member = memberRepository.findById(loginMember.getId()).orElse(null);
        if (member == null) {
            session.invalidate();
            return "redirect:/";
        }
        if ("ADMIN".equals(member.getRole())) {
            rttr.addFlashAttribute("error", "관리자 계정은 탈퇴할 수 없습니다.");
            return "redirect:/members/mypage";
        }
        if (!member.getPassword().equals(password)) {
            rttr.addFlashAttribute("error", "비밀번호가 일치하지 않아 탈퇴하지 못했습니다.");
            return "redirect:/members/mypage";
        }
        if (memberService.hasActiveRental(member.getId())) {
            rttr.addFlashAttribute("error", "진행 중인 캐리어 대여(예약/이용 중)가 있어 탈퇴할 수 없습니다. 반납 또는 취소 후 다시 시도해 주세요.");
            return "redirect:/members/mypage";
        }

        memberService.withdraw(member.getId());
        session.invalidate();
        return "redirect:/?withdrawn=1";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}