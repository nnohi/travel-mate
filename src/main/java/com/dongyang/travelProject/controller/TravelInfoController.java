package com.dongyang.travelProject.controller;

import com.dongyang.travelProject.dto.TravelInfoDto;
import com.dongyang.travelProject.service.TravelInfoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@RequestMapping("/info")
public class TravelInfoController {

    @Autowired
    private TravelInfoService travelInfoService;

    // 국내·해외 어떤 도시/나라든 실시간 API + 알고리즘으로 통합 조회
    @GetMapping
    public String infoPage(@RequestParam(defaultValue = "도쿄") String city,
                           @RequestParam(required = false) String country,
                           @RequestParam(required = false) String countryCode,
                           @RequestParam(required = false) Double lat,
                           @RequestParam(required = false) Double lon,
                           @RequestParam(required = false) String timezone,
                           @RequestParam(required = false) String from,
                           HttpSession session,
                           Model model) {

        TravelInfoDto info = travelInfoService.getTravelInfo(city, country, countryCode, lat, lon, timezone, from);
        model.addAttribute("from", from == null ? "" : from);   // 입력한 출발지를 검색창에 그대로 남겨두기

        model.addAttribute("loginMember", session.getAttribute("loginMember"));
        model.addAttribute("info", info);
        return "info/index";
    }

    // 검색창 실시간 자동완성 API (국내 + 해외 도시/국가 검색)
    @GetMapping("/search")
    @ResponseBody
    @SuppressWarnings("rawtypes")
    public List searchCities(@RequestParam String keyword) {
        return travelInfoService.searchLocations(keyword);
    }
}