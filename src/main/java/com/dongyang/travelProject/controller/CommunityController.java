package com.dongyang.travelProject.controller;

import com.dongyang.travelProject.dto.CommunityPostDto;
import com.dongyang.travelProject.entity.CommunityCommentEntity;
import com.dongyang.travelProject.entity.CommunityPostEntity;
import com.dongyang.travelProject.entity.MemberEntity;
import com.dongyang.travelProject.repository.CommunityCommentRepository;
import com.dongyang.travelProject.service.TravelFeatureService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/community")
public class CommunityController {

    @Autowired
    private TravelFeatureService travelFeatureService;
    @Autowired
    private CommunityCommentRepository communityCommentRepository;

    @GetMapping
    public String list(@RequestParam(defaultValue = "ALL") String category,
                       @RequestParam(required = false) String keyword,
                       HttpSession session,
                       Model model) {
        List<CommunityPostEntity> posts = travelFeatureService.searchPosts(category, keyword);
        model.addAttribute("loginMember", session.getAttribute("loginMember"));
        model.addAttribute("posts", posts);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        return "community/list";
    }

    @GetMapping("/new")
    public String newForm(HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        model.addAttribute("loginMember", loginMember);
        return "community/new";
    }

    @PostMapping("/new")
    public String create(CommunityPostDto dto, HttpSession session, RedirectAttributes rttr) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        travelFeatureService.createPost(loginMember, dto);
        rttr.addFlashAttribute("msg", "게시글이 등록되었습니다.");
        return "redirect:/community";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        CommunityPostEntity post = travelFeatureService.getPostAndIncreaseView(id);
        List<CommunityCommentEntity> comments = communityCommentRepository.findByPostIdOrderByIdAsc(id);

        boolean canEdit = loginMember != null && (post.getMemberId().equals(loginMember.getId()) || loginMember.isAdmin());

        model.addAttribute("loginMember", loginMember);
        model.addAttribute("post", post);
        model.addAttribute("comments", comments);
        model.addAttribute("canEdit", canEdit);
        return "community/detail";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, CommunityPostDto dto, HttpSession session, RedirectAttributes rttr) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        try {
            travelFeatureService.updatePost(id, loginMember, dto);
            rttr.addFlashAttribute("msg", "게시글이 수정되었습니다.");
        } catch (Exception e) {
            rttr.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/community/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes rttr) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        try {
            travelFeatureService.deletePost(id, loginMember);
            rttr.addFlashAttribute("msg", "게시글이 삭제되었습니다.");
        } catch (Exception e) {
            rttr.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/community";
    }

    @PostMapping("/{id}/comments")
    public String addComment(@PathVariable Long id,
                             @RequestParam String content,
                             HttpSession session,
                             RedirectAttributes rttr) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        try {
            travelFeatureService.addComment(id, loginMember, content);
            rttr.addFlashAttribute("msg", "댓글이 등록되었습니다.");
        } catch (Exception e) {
            rttr.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/community/" + id;
    }

    @PostMapping("/{id}/comments/{commentId}/delete")
    public String deleteComment(@PathVariable Long id,
                                @PathVariable Long commentId,
                                HttpSession session,
                                RedirectAttributes rttr) {
        MemberEntity loginMember = (MemberEntity) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/members/login";

        try {
            travelFeatureService.deleteComment(commentId, loginMember);
            rttr.addFlashAttribute("msg", "댓글이 삭제되었습니다.");
        } catch (Exception e) {
            rttr.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/community/" + id;
    }
}