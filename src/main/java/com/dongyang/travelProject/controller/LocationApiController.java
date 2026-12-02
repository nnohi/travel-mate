package com.dongyang.travelProject.controller;

import com.dongyang.travelProject.dto.LocationDto;
import com.dongyang.travelProject.service.LocationSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
public class LocationApiController {

    @Autowired
    private LocationSearchService locationSearchService;

    // 1. 전체 국가 목록 API
    @GetMapping("/countries")
    public List<LocationDto> countries() {
        return locationSearchService.getAllCountries();
    }

    // 2. 선택한 국가의 도시 목록 API
    @GetMapping("/cities")
    public List<String> cities(@RequestParam String country) {
        return locationSearchService.getCitiesByCountry(country);
    }

    // 3. 선택한 도시의 위도/경도/시간대 API
    @GetMapping("/detail")
    public LocationDto detail(@RequestParam String city,
                              @RequestParam(required = false) String country) {
        return locationSearchService.getCityDetail(city, country);
    }
}