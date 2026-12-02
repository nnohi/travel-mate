package com.dongyang.travelProject.controller;

import com.dongyang.travelProject.entity.MemberEntity;
import com.dongyang.travelProject.repository.CarrierRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    @Autowired
    private CarrierRepository carrierRepository;

    @GetMapping("/")
    public String home(@RequestParam(required = false) String withdrawn, HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        model.addAttribute("loginMember", loginMember);
        if (withdrawn != null) {
            model.addAttribute("msg", "회원 탈퇴가 완료되었습니다. 그동안 이용해 주셔서 감사합니다.");
        }
        model.addAttribute("carriers", carrierRepository.findAll());
        return "index";
    }
}