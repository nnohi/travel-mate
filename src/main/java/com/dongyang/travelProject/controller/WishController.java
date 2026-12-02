package com.dongyang.travelProject.controller;

import com.dongyang.travelProject.entity.CarrierEntity;
import com.dongyang.travelProject.entity.MemberEntity;
import com.dongyang.travelProject.entity.WishEntity;
import com.dongyang.travelProject.repository.CarrierRepository;
import com.dongyang.travelProject.repository.WishRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/wishes")
public class WishController {

    @Autowired
    private WishRepository wishRepository;
    @Autowired
    private CarrierRepository carrierRepository;

    @GetMapping
    public String list(HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        model.addAttribute("loginMember", loginMember);
        model.addAttribute("wishes", wishRepository.findByMemberId(loginMember.getId()));
        return "wishes/list";
    }

    @PostMapping("/toggle")
    public String toggle(@RequestParam Long carrierId,
                         @RequestParam(defaultValue = "/wishes") String redirectUrl,
                         HttpSession session, RedirectAttributes rttr) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        WishEntity existing = wishRepository.findByMemberIdAndCarrierId(loginMember.getId(), carrierId).orElse(null);
        if (existing != null) {
            wishRepository.delete(existing);
            rttr.addFlashAttribute("msg", "찜 목록에서 해제되었습니다.");
        } else {
            CarrierEntity carrier = carrierRepository.findById(carrierId).orElse(null);
            if (carrier == null) {
                throw new IllegalArgumentException("캐리어를 찾을 수 없습니다.");
            }
            WishEntity wish = new WishEntity(
                    null, loginMember.getId(), carrier.getId(),
                    carrier.getName(), carrier.getSizeInch(), carrier.getDailyPrice(), carrier.getImageUrl()
            );
            wishRepository.save(wish);
            rttr.addFlashAttribute("msg", "찜 목록에 추가되었습니다.");
        }
        return "redirect:" + redirectUrl;
    }
}