package com.dongyang.travelProject.controller;

import com.dongyang.travelProject.dto.RentalRequestDto;
import com.dongyang.travelProject.entity.CartItemEntity;
import com.dongyang.travelProject.entity.MemberEntity;
import com.dongyang.travelProject.repository.CartItemRepository;
import com.dongyang.travelProject.service.RentalService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private RentalService rentalService;

    @GetMapping
    public String list(HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        List<CartItemEntity> items = cartItemRepository.findByMemberId(loginMember.getId());
        int grandTotal = 0;
        for (CartItemEntity item : items) {
            grandTotal += item.getTotalPrice();
        }

        model.addAttribute("loginMember", loginMember);
        model.addAttribute("cartItems", items);
        model.addAttribute("grandTotal", grandTotal);
        model.addAttribute("hasItems", !items.isEmpty());
        return "cart/list";
    }

        @PostMapping("/add")
    public String add(RentalRequestDto dto,
                      HttpSession session, RedirectAttributes rttr) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        try {
            rentalService.addToCart(loginMember.getId(), dto.getCarrierId(), dto.getTripPlanId(),
                    dto.getRentalStart(), dto.getRentalEnd(), dto.getReceiveMethod(),
                    dto.getDeliveryAddress(), dto.getPickupHub());
            rttr.addFlashAttribute("msg", "장바구니에 담았습니다.");
            return "redirect:/cart";
        } catch (Exception e) {
            rttr.addFlashAttribute("error", e.getMessage());
            return "redirect:/carriers/" + dto.getCarrierId();
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        // 내 장바구니 항목일 때만 삭제
        CartItemEntity item = cartItemRepository.findById(id).orElse(null);
        if (item != null && item.getMemberId().equals(loginMember.getId())) {
            cartItemRepository.delete(item);
        }
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(HttpSession session, RedirectAttributes rttr) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        try {
            rentalService.checkoutCart(loginMember);
            rttr.addFlashAttribute("msg", "장바구니 상품 일괄 대여 예약이 완료되었습니다!");
            return "redirect:/rentals/my";
        } catch (Exception e) {
            rttr.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
    }
}