package com.dongyang.travelProject.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LocationDto {
    private String korName;    // 한글 국가명 또는 도시명 (예: 일본)
    private String engName;    // 영문 국가명 (예: Japan)
    private String capital;    // 수도 (예: Tokyo)
    private Double latitude;   // 위도
    private Double longitude;  // 경도
    private String timezone;   // 시간대 (예: Asia/Tokyo)
}